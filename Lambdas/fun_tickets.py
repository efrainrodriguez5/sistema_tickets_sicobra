import json
import os
import uuid
from datetime import datetime, timedelta, timezone
from decimal import Decimal
import boto3
from boto3.dynamodb.conditions import Attr

# Inicialización de DynamoDB
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'tickets')
HISTORIAL_TABLE = os.environ.get('HISTORIAL_TABLE', 'historial')
table = dynamodb.Table(TABLE_NAME)
historial = dynamodb.Table(HISTORIAL_TABLE)

# Reglas del negocio de Sicobra Soporte
SLA_HORAS = {"Alta": 4, "Media": 8, "Baja": 24}
ESTADOS = ["Abierto", "Asignado", "En proceso", "Suspendido", "Cerrado"]
OBLIGATORIOS = ["asunto", "area", "categoria", "prioridad", "solicitanteId"]
EDITABLES = ["asunto", "descripcion", "area", "categoria", "prioridad",
             "tecnicoId", "tecnicoNombre", "solucion",
             "calificacion", "comentarioCalificacion"]


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def ahora_iso():
    return datetime.now(timezone.utc).isoformat(timespec='seconds')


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


def registrar_historial(ticket_id, accion, responsable, estado_anterior, estado_nuevo):
    historial.put_item(Item={
        "id_historial": str(uuid.uuid4()),
        "ticketId": ticket_id,
        "fecha": datetime.now(timezone.utc).isoformat(timespec='milliseconds'),
        "accion": accion,
        "responsable": responsable or "",
        "estadoAnterior": estado_anterior or "",
        "estadoNuevo": estado_nuevo or ""
    })


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id}) y de consulta (?estado=...)
        path_parameters = event.get('pathParameters') or {}
        ticket_id = path_parameters.get('id')
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /tickets)  filtros opcionales: ?solicitanteId= ?tecnicoId= ?estado=
        if http_method == 'GET' and not ticket_id:
            filtro = None
            for campo in ["solicitanteId", "tecnicoId", "estado"]:
                if query.get(campo):
                    condicion = Attr(campo).eq(query[campo])
                    filtro = condicion if filtro is None else filtro & condicion

            kwargs = {"FilterExpression": filtro} if filtro is not None else {}
            response = table.scan(**kwargs)
            items = response.get('Items', [])
            while 'LastEvaluatedKey' in response:
                response = table.scan(ExclusiveStartKey=response['LastEvaluatedKey'], **kwargs)
                items.extend(response.get('Items', []))

            # Del más reciente al más antiguo
            items.sort(key=lambda t: t.get('fechaCreacion', ''), reverse=True)

            body = {
                "success": True,
                "data": {
                    "items": items,
                    "nextKey": None
                },
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 2. BUSCAR POR ID (GET /tickets/{id})
        elif http_method == 'GET' and ticket_id:
            response = table.get_item(Key={'id_tickets': ticket_id})
            item = response.get('Item')

            if not item:
                return error(404, "Ticket no encontrado")

            body = {
                "success": True,
                "data": item,
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 3. INSERTAR (POST /tickets)  el id lo genera la Lambda
        elif http_method == 'POST':
            data = json.loads(event.get('body') or '{}')

            # Validar campos obligatorios y prioridad
            faltan = [c for c in OBLIGATORIOS if not data.get(c)]
            if faltan:
                return error(400, "Faltan campos obligatorios: " + ", ".join(faltan))
            if data['prioridad'] not in SLA_HORAS:
                return error(400, "Prioridad inválida. Use Alta, Media o Baja")
            if not 5 <= len(data['asunto']) <= 80:
                return error(400, "El asunto debe tener entre 5 y 80 caracteres")

            # Generar id (uuid) y código TKT
            generated_id = str(uuid.uuid4())
            creado = datetime.now(timezone.utc)
            fecha_creacion = creado.isoformat(timespec='seconds')

            item = {
                "id_tickets": generated_id,
                "codigo": "TKT-" + generated_id[:6].upper(),
                "asunto": data.get('asunto'),
                "descripcion": data.get('descripcion', ''),
                "area": data.get('area'),
                "categoria": data.get('categoria'),
                "prioridad": data.get('prioridad'),
                "estado": "Abierto",
                "solicitanteId": data.get('solicitanteId'),
                "solicitanteNombre": data.get('solicitanteNombre', ''),
                "fechaCreacion": fecha_creacion,
                "fechaActualizacion": fecha_creacion,
                # Calcular slaVence según la prioridad
                "slaVence": (creado + timedelta(hours=SLA_HORAS[data['prioridad']])).isoformat(timespec='seconds')
            }

            table.put_item(Item=item)

            # Registrar historial
            registrar_historial(generated_id, "Creación", item['solicitanteNombre'], "", "Abierto")

            body = {
                "success": True,
                "data": item,
                "timestamp": get_timestamp()
            }
            return build_response(201, body)

        # 4. ACTUALIZAR (PUT /tickets/{id})  asignar, cambiar estado, cerrar o calificar
        elif http_method == 'PUT' and ticket_id:
            data = json.loads(event.get('body') or '{}')

            actual = table.get_item(Key={'id_tickets': ticket_id}).get('Item')
            if not actual:
                return error(404, "Ticket no encontrado")

            if 'prioridad' in data and data['prioridad'] not in SLA_HORAS:
                return error(400, "Prioridad inválida. Use Alta, Media o Baja")

            estado_anterior = actual.get('estado')
            nuevo_estado = data.get('estado', estado_anterior)
            if nuevo_estado not in ESTADOS:
                return error(400, "Estado inválido. Use: " + ", ".join(ESTADOS))

            # Al asignar un técnico a un ticket Abierto pasa a Asignado (HU14)
            if data.get('tecnicoId') and estado_anterior == "Abierto" and 'estado' not in data:
                nuevo_estado = "Asignado"

            # Para cerrar se exige la solución (HU07)
            if nuevo_estado == "Cerrado" and not (data.get('solucion') or actual.get('solucion')):
                return error(400, "Para cerrar el ticket registre la solución")

            # Solo se copian los campos permitidos; el resto se conserva
            item = dict(actual)
            for campo in EDITABLES:
                if campo in data:
                    item[campo] = data[campo]
            item['estado'] = nuevo_estado
            item['fechaActualizacion'] = ahora_iso()

            # Guardar 1.ª respuesta del técnico (indicador H3)
            if data.get('actorRol') == "tecnico" and not actual.get('fechaPrimeraRespuesta'):
                item['fechaPrimeraRespuesta'] = item['fechaActualizacion']

            # Al cerrar: fecha de cierre y si se cumplió el SLA
            if nuevo_estado == "Cerrado" and estado_anterior != "Cerrado":
                item['fechaCierre'] = item['fechaActualizacion']
                item['dentroSla'] = item['fechaCierre'] <= actual.get('slaVence', '')

            table.put_item(Item=item)

            # Registrar historial
            if 'tecnicoId' in data and data.get('tecnicoId') != actual.get('tecnicoId'):
                registrar_historial(ticket_id, "Asignación", data.get('actorNombre'), estado_anterior, nuevo_estado)
            elif nuevo_estado != estado_anterior:
                registrar_historial(ticket_id, "Cambio de estado", data.get('actorNombre'), estado_anterior, nuevo_estado)
            elif 'calificacion' in data:
                registrar_historial(ticket_id, "Calificación", data.get('actorNombre'), estado_anterior, nuevo_estado)

            body = {
                "success": True,
                "data": item,
                "timestamp": get_timestamp()
            }
            return build_response(200, body)

        # 5. ELIMINAR (DELETE /tickets/{id})  solo para limpiar datos de prueba
        elif http_method == 'DELETE' and ticket_id:
            table.delete_item(Key={'id_tickets': ticket_id})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except Exception as e:
        print("ERROR:", str(e))  # Se ve en CloudWatch Logs
        return build_response(500, {
            "success": False,
            "error": str(e),
            "timestamp": get_timestamp()
        })
