import json
import os
from datetime import datetime, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Attr

# Inicialización de DynamoDB
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'historial')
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

        # Extraer parámetros de ruta (/historial/{ticketId}) o de consulta (?ticketId=)
        path_parameters = event.get('pathParameters') or {}
        query = event.get('queryStringParameters') or {}
        ticket_id = path_parameters.get('ticketId') or path_parameters.get('id') or query.get('ticketId')

        # 1. LISTAR EVENTOS DEL TICKET (GET /historial?ticketId=  o  GET /historial/{ticketId})
        if http_method == 'GET':
            if not ticket_id:
                return build_response(400, {
                    "success": False,
                    "message": "Indique el ticketId",
                    "timestamp": get_timestamp()
                })

            filtro = Attr('ticketId').eq(ticket_id)
            response = table.scan(FilterExpression=filtro)
            items = response.get('Items', [])
            while 'LastEvaluatedKey' in response:
                response = table.scan(FilterExpression=filtro,
                                      ExclusiveStartKey=response['LastEvaluatedKey'])
                items.extend(response.get('Items', []))

            # Del más reciente al más antiguo
            items.sort(key=lambda h: h.get('fecha', ''), reverse=True)

            body = {
                "success": True,
                "data": {
                    "items": items,
                    "nextKey": None
                },
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # El historial lo escribe fun_tickets; desde la app solo se consulta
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
