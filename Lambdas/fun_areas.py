import json
import os
from datetime import datetime, timezone
from decimal import Decimal
import boto3

# Inicialización de DynamoDB
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'areas')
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


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id})
        path_parameters = event.get('pathParameters') or {}
        area_id = path_parameters.get('id')

        # 1. LISTAR (GET /areas)  catálogo para las listas desplegables de la app
        if http_method == 'GET' and not area_id:
            response = table.scan()
            items = response.get('Items', [])
            while 'LastEvaluatedKey' in response:
                response = table.scan(ExclusiveStartKey=response['LastEvaluatedKey'])
                items.extend(response.get('Items', []))

            # Orden alfabético para mostrar en la lista
            items.sort(key=lambda a: a.get('nombre', ''))

            body = {
                "success": True,
                "data": {
                    "items": items,
                    "nextKey": None
                },
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 2. BUSCAR POR ID (GET /areas/{id})  categorías de un área
        elif http_method == 'GET' and area_id:
            response = table.get_item(Key={'id_areas': area_id})
            item = response.get('Item')

            if not item:
                return build_response(404, {
                    "success": False,
                    "message": "Área no encontrada",
                    "timestamp": get_timestamp()
                })

            body = {
                "success": True,
                "data": item,
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # El catálogo es de solo lectura desde la app
        else:
            return build_response(400, {
                "success": False,
                "message": "Ruta o método no soportado",
                "timestamp": get_timestamp()
            })

    except Exception as e:
        print("ERROR:", str(e))  # Se ve en CloudWatch Logs
        return build_response(500, {
            "success": False,
            "error": str(e),
            "timestamp": get_timestamp()
        })
