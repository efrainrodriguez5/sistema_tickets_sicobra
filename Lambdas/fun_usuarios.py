import json
import os
import hashlib
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Attr

# Inicialización de DynamoDB
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'usuarios')
table = dynamodb.Table(TABLE_NAME)

ROLES = ["colaborador", "tecnico", "jefe_ti"]


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def build_response(status_code, body=None):
    response = {
        'statusCode': status_code,
        'headers': {
            'Content-Type': 'application/json'
        }
    }
    if body is not None:
        response['body'] = json.dumps(body, cls=DecimalEncoder, ensure_ascii=False)
    return response


def error(status_code, message):
    return build_response(status_code, {
        "success": False,
        "message": message,
        "timestamp": get_timestamp()
    })


def sin_password(usuario):
    # Nunca se devuelve el hash de la contraseña a la app
    return {k: v for k, v in usuario.items() if k != 'passwordHash'}


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')
        path = http_context.get('path', '')

        # Extraer parámetros de ruta ({id}) y de consulta (?rol=)
        path_parameters = event.get('pathParameters') or {}
        usuario_id = path_parameters.get('id')
        query = event.get('queryStringParameters') or {}

        # 1. LOGIN (POST /usuarios/login)  compara el hash SHA-256 de la contraseña
        if http_method == 'POST' and path.endswith('/login'):
            data = json.loads(event.get('body') or '{}')
            correo = (data.get('correo') or '').strip().lower()
            password = data.get('password') or ''

            if not correo or not password:
                return error(400, "Ingrese correo y contraseña")

            response = table.scan(FilterExpression=Attr('correo').eq(correo))
            items = response.get('Items', [])
            while 'LastEvaluatedKey' in response:
                response = table.scan(FilterExpression=Attr('correo').eq(correo),
                                      ExclusiveStartKey=response['LastEvaluatedKey'])
                items.extend(response.get('Items', []))

            password_hash = hashlib.sha256(password.encode('utf-8')).hexdigest()

            # Mismo mensaje si no existe el correo o la clave no coincide
            if not items or items[0].get('passwordHash') != password_hash:
                return error(401, "Correo o contraseña incorrectos")

            usuario = items[0]
            if not usuario.get('activo', True):
                return error(403, "Usuario inactivo. Comuníquese con TI")

            body = {
                "success": True,
                "data": sin_password(usuario),
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 2. LISTAR (GET /usuarios)  ?rol=tecnico para la lista de técnicos al asignar
        elif http_method == 'GET' and not usuario_id:
            rol = query.get('rol')
            if rol and rol not in ROLES:
                return error(400, "Rol inválido. Use: " + ", ".join(ROLES))

            kwargs = {}
            if rol:
                kwargs["FilterExpression"] = Attr('rol').eq(rol) & Attr('activo').eq(True)

            response = table.scan(**kwargs)
            items = response.get('Items', [])
            while 'LastEvaluatedKey' in response:
                response = table.scan(ExclusiveStartKey=response['LastEvaluatedKey'], **kwargs)
                items.extend(response.get('Items', []))

            items = [sin_password(u) for u in items]
            items.sort(key=lambda u: u.get('nombre', ''))

            body = {
                "success": True,
                "data": {
                    "items": items,
                    "nextKey": None
                },
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 3. BUSCAR POR ID (GET /usuarios/{id})
        elif http_method == 'GET' and usuario_id:
            response = table.get_item(Key={'id_usuarios': usuario_id})
            item = response.get('Item')

            if not item:
                return error(404, "Usuario no encontrado")

            body = {
                "success": True,
                "data": sin_password(item),
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        else:
            return error(400, "Ruta o método no soportado")

    except Exception as e:
        print("ERROR:", str(e))  # Se ve en CloudWatch Logs
        return build_response(500, {
            "success": False,
            "error": str(e),
            "timestamp": get_timestamp()
        })
