Repositorio del proyecto Sicobra Soporte – Grupo 5
https://github.com/efrainrodriguez5/sistema_tickets_sicobra

El repositorio contiene:

Código fuente de la app Android: carpeta app/, hecha en Kotlin con Jetpack Compose, patrón MVVM y Retrofit.
Código de las funciones Lambda: carpeta Lambdas/, en Python 3.15.
fun_tickets.py: tablas tickets e historial
fun_usuarios.py: tabla usuarios
fun_areas.py: tabla areas
fun_historial.py: tabla historial
fun_articulos.py: tabla articulos
Archivo BASE_DE_DATOS_Y_ENDPOINTS.txt: los nombres de las tablas, sus campos y los endpoints.

Tablas y campos (DynamoDB)

tickets: id_tickets, codigo, asunto, descripcion, area, categoria, prioridad, estado, solicitanteId, solicitanteNombre, tecnicoId, tecnicoNombre, fechaCreacion, fechaActualizacion, slaVence, fechaPrimeraRespuesta, fechaCierre, dentroSla, solucion, calificacion, comentarioCalificacion
usuarios: id_usuarios, nombre, correo, passwordHash, rol, activo
areas: id_areas, nombre, categorias
historial: id_historial, ticketId, fecha, accion, responsable, estadoAnterior, estadoNuevo
articulos: id_articulos, titulo, resumen, pasos, palabrasClave, vecesUtil

Endpoints (API Gateway)

apitickets (https://b19wdg2lg1.execute-api.us-east-1.amazonaws.com): GET /tickets, POST /tickets, GET /tickets/{id}, PUT /tickets/{id}, DELETE /tickets/{id}
apiusuarios (https://3a1h2tipwe.execute-api.us-east-1.amazonaws.com): POST /login, GET /usuarios
apiareas (https://ck0x4kedne.execute-api.us-east-1.amazonaws.com): GET /areas
apihistorial (https://2vj3u1efme.execute-api.us-east-1.amazonaws.com): GET /historial/{id}
apiArticulos (https://gh8q1h4y89.execute-api.us-east-1.amazonaws.com): GET /articulos, GET /articulos/{id}, PUT /articulos/{id}