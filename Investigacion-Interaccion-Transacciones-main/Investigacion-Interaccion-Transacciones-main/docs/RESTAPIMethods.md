# API Methods 
There are the methods to create a recharge, get a transactions or get all transactions. 

## Create Recharge 
````shell
POST /api/recharges
````
Request:
````shell 
{
  "userId": 123456,
  "phoneNumber": "88887777",
  "amount": 1000
}
````
Response: 
````shell 
{
  "transactionId": "uuid",
  "status": "PENDING"
}
````

## Get Transaction 

````shell
GET /api/recharges/{transactionId}
````
Request:
````shell 
{
  "transactionId": c40a8507-3f9f-4c5a-b6e8-422ffa27ecef
}
````

Response: 
````shell 
{
  "transactionId": "uuid",
  "status": "PENDING/CONFIRMED/DENIED"
}
````

## Get All Transactions

````shell
GET /api/recharges
````