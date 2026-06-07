# Guía de pruebas para cumplir tanto con el correcto funcionamiento como con las características arquitectónicas mínimas

## Validación del entorno 
Luego de correr 
````Shell
docker compose up -d
````
realizar un 
````Shell
docker ps
````
y debería verse lo siguiente en consola

![Servicios en docker](images/docker.png)

## Swagger 

### En el swagger se debe ser capaz de ver y utilizar tres métodos: 

- GET Method: /api/recharges --> Traer todos los estados de las transacciones

![Get all transactions](images/allTransactions.png)

![Response](images/allTransactionsResponse.png)

- GET Method: /api/recharges/{transactionId} --> Traer una transacción por Id

![Get transaction by Id](images/transaction.png)

![Response](images/transactionResponse.png)

- POST Method: /api/recharges --> Crear una petición de recarga

![Create a recharge](images/createRecharge.png)

![Response](images/createRechargeResponse.png)

## Rendimiento
Con esta prueba podemos verificar la primera característica arquitectónica.

Podemos ver que la respuesta al método POST se da en una cierta cantidad de Milisegundos y un atributo booleano si cumple con responder en menos de un segundo al cliente

![Respuesta en menos de un segundo](images/performance.png)

## Escalabilidad
Con esta prueba podemos verificar la segunda característica arquitectónica. 

El sistema puede recibir múltiples peticiones sin afectar su funcionamiento o sufrir una caída por alta concurrencia, lo mismo se hace garantizando la restricción de solo 10 peticiones concurrentes al banco. El banco solo recibe 10 pero las demás peticiones no se pueden simplemente descartar, debemos controlarlas y se hace por medio de una cola con Redis lo que permite escalar el funcionamiento del sistema aunque se mantenga la concurrencia máxima en el banco. 

![Uso de cola con redis](images/scalability.png)

## Reliability 
Con esta prueba podemos verificar la tercera característica arquitectónica. 

El sistema tiene que garantizar operación continua inclusive aunque el banco no esté en funcionamiento, siendo capaz de realizar inclusive 3 reintentos si de un TIMEOUT se trata. Cuando el banco se encuentra innoperativo el sistema tendrá una exception con el TCP socket porque no se podrá conectar al banco, lo mismo hará que la petición tenga estado "PENDING" y vuelva a enviarse. 

El sistema tiene tanto el procedimiento de retry como un delay para evitar que se hagan 3 peticiones seguidas sin darle espacio de recuperación al banco. El flujo de la prueba es el siguiente: 

- Banco en estado innoperativo

![Banco innoperativo](images/bankDown.png)

- Petición hecha mientras el banco está fuera de funcionamiento

![Petición con estado PENDING](images/pendingRequest.png)

- Banco vuelva a estado operativo

![Banco operativo de nuevo](images/bankUp.png)

- El banco confirma la transacción porque se recuperó y la petición realizó el retry cuando tuvo un TIMEOUT 

![Petición con estado CONFIRMED o FAILED dependiendo de la lógica de negocio del banco](images/ResponseRequest.png) 

Aunque el sistema haya tenido una excepción por el TIMEOUT fue capaz de identificarla y gestionarla de manera correcta, con la lógica del reintento en el envío de la petición.

![TCP Error](images/tcpError.png)

![Gestión del TCP Error](images/retryInLogs.png)

## Scripts 

### Crear peticiones masivas
Este script tiene como función probar una cantidad grande de transacciones al mismo tiempo en el sistema

![Prueba peticiones masivas](images/massiveRequests.png)

### Monitorear estado en vivo de las peticiones
Este script nos permite monitorear en vivo el estado de las transacciones activas 

![Prueba monitoreo](images/liveMonitoring.png)

![Prueba monitoreo final](images/liveMonitoring2.png)