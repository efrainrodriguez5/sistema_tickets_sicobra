import json
import os
import unicodedata
from datetime import datetime, timezone
from decimal import Decimal
import boto3

# Inicialización de DynamoDB
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'articulos')
table = dynamodb.Table(TABLE_NAME)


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


def normalizar(texto):
    # Minúsculas y sin tildes para comparar palabras clave
    texto = unicodedata.normalize('NFD', (texto or '').lower())
    return ''.join(c for c in texto if unicodedata.category(c) != 'Mn')


def listar_todos():
    response = table.scan()
    items = response.get('Items', [])
    while 'LastEvaluatedKey' in response:
        response = table.scan(ExclusiveStartKey=response['LastEvaluatedKey'])
        items.extend(response.get('Items', []))
    return items


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id}) y de consulta (?texto=)
        path_parameters = event.get('pathParameters') or {}
        articulo_id = path_parameters.get('id')
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR / SUGERIR (GET /articulos)
        #    Sin parámetros: lista todos los artículos.
        #    Con ?texto=: devuelve solo los artículos cuyas palabras clave aparecen
        #    en el texto (asunto o descripción del ticket), ordenados por coincidencias.
        if http_method == 'GET' and not articulo_id:
            items = listar_todos()
            texto = normalizar(query.get('texto'))

            if texto:
                sugeridos = []
                for art in items:
                    claves = [normalizar(p) for p in art.get('palabrasClave', [])]
                    coincidencias = sum(1 for p in claves if p and p in texto)
                    if coincidencias > 0:
                        sugeridos.append((coincidencias, art))
                sugeridos.sort(key=lambda x: (x[0], x[1].get('vecesUtil', 0)), reverse=True)
                items = [art for _, art in sugeridos]
            else:
                items.sort(key=lambda a: a.get('titulo', ''))

            body = {
                "success": True,
                "data": {
                    "items": items,
                    "nextKey": None
                },
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 2. BUSCAR POR ID (GET /articulos/{id})
        elif http_method == 'GET' and articulo_id:
            response = table.get_item(Key={'id_articulos': articulo_id})
            item = response.get('Item')

            if not item:
                return error(404, "Artículo no encontrado")

            body = {
                "success": True,
                "data": item,
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 3. MARCAR COMO ÚTIL (PUT /articulos/{id})  suma 1 a vecesUtil
        #    El colaborador indica que el artículo resolvió su problema sin abrir ticket.
        elif http_method == 'PUT' and articulo_id:
            actual = table.get_item(Key={'id_articulos': articulo_id}).get('Item')
            if not actual:
                return error(404, "Artículo no encontrado")

            response = table.update_item(
                Key={'id_articulos': articulo_id},
                UpdateExpression='SET vecesUtil = if_not_exists(vecesUtil, :cero) + :uno',
                ExpressionAttributeValues={':cero': 0, ':uno': 1},
                ReturnValues='ALL_NEW'
            )

            body = {
                "success": True,
                "data": response.get('Attributes'),
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # El contenido del catálogo se administra desde la consola de DynamoDB
        else:
            return error(400, "Ruta o método no soportado")

    except Exception as e:
        print("ERROR:", str(e))  # Se ve en CloudWatch Logs
        return build_response(500, {
            "success": False,
            "error": str(e),
            "timestamp": get_timestamp()
        })
