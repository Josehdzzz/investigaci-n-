# ACME Virtual Wallet - Recharge Processing System
Implementation for the Transactions Management with Multiple Systems Kata

## Authors: 
- Jesús Castillo Salazar C21845
- Jose Hernández Arce C23694
- Josue Barboza Montenegro C20973

## Overview 

This project implements a distributed recharge processing for Acme Corporation Virtual Wallet, this solution was designed to follows architectural characteristics like performance, reliability, scalability and maintainability. 

The system integrates with with an external Bank API(simulated for this demo) using: 

- TCP/IP sockets
- Fixed- width plain text messages or requests
- Asynchronous processing with Redis(Queues)
- Retry processing for failed transactions and timeout handling
- Transaction persistence using PostgreSql
- Real-time monitoring using Swagger, logs and monitoring scripts

### Problem Context 

Acme Corporation needs to process phone recharges through an external bank provider.

The bank exposes a legacy TCP/IP API with the following constraints:
- Only accepts 10 concurrent requests
- Uses fixed-width plain text protocol
- Requires a 2-step confirmation process
- Transactions expire after 10 seconds if not confirmed
- Retrying the same transaction ID is not allowed

The system must guarantee:
- Fast user response times (<1 second)
- Reliable recharge processing
- Fault tolerance
- Scalability under high load

### Architecture 

### Technologies Used

| Technology | Purpose |
| :---: | :-----: |
| Java 21 | Main Developement language |
| Spring Boot | REST API |
| Python | Bank Simulator |
| Redis | Async processing |
| TCP Sockets | Bank communication |
| H2 Database | Persistence |
| JPA/Hibernate | ORM |
| Swagger/OpenAPI | API Documentation |
| Logback | Logging System |
| PowerShell | Monitoring & automation |

## Main Features 

### Async Recharge Processing 
The recharge requests are processed asynchronously using Redis to control queues which allows: 
- Fast HTTP responses 
- Queue buffering 
- Better scalability controlling multiple recharge requests that could overwhelmed the system exceeding the maximum quantity of request. 
- Decoupled architecture

### TCP/IP Bank Integration 
The communication with the Bank API is implemented using raw sockets, maintaining the required format which field is fixed-width and left-padded with zeros, The number in parethesis indicates the field length in characthers for each one: 
- (1)R: Command to request a service.
- (4)0001: Service ID.
- (23)00000000000000000001234566: User ID (e.g., 123456 padded to 23 chars).
- (25)0000000000000098765432: Phone number to recharge (e.g., 98765432 padded to 25 chars).
- (11)00000100000: Amount to recharge (last 2 digits represent cents, e.g., 1000.00 → 00000100000).

#### Example recharge request: 
````shell
R00010000000000000000012345600000000000000098765432000000100000
```` 

### Confirmation Flow 
This implementation support the next confirmation flow to the client: 
- Recharge Request 
- ACK validation
- Confirmation request 
- Final confirmation

### Time Handling 
The system controls when the bank does not respond within 10 seconds doing the folling: 
- Transaction is marked as TIMEOUT
- When a request is mark as TIMEOUT the Retry mechanism is triggered

### Retry Mechanism 
When a trasaction is marked as TIMEOUT the system automatically triggered this retry mechanism which retries failed transactions up to 3 times. Supporting real retry scenarios: 
- TCP timeout
- Temporary communication errors

### Concurrency control 
Redis helps to manage the concurrent consumers in a queue when the concurrente consumer exceed 10, this guarantees compliance with the previous bank restriction. 

### Persistence
Transactions are stored in the database with statuses:
- PENDING 
- PROCESSING
- CONFIRMED 
- FAILED

### Monitoring 
This project includes: 
- Real-time transaction monitoring scripts(monitor-transactions.ps1)
- Redis in logs
- Structured and distributed logs

## Logging system
The logs information is separated by responsability and are available in console and log files: 

| Log File | Purpose |
| :---: | :-----: |
| app.log | General application logs |
| error.log | Errors and exceptions |
| tcp.log | TCP communication |

## API Endpoints 
API endpoints are available: 
- Postman 
- Swagger "http://localhost:8080/swagger-ui.html"
- Scripts for stress test(create-recharges-flow.ps1)

### API Methods 
Take a look for the REST API methods documentation in the docs folder
````shell
docs\RESTAPIMethods.md
````

## Running the project 
Prerequisites 
- Java 21
- Python 
- Maven 
- Redis
- Postgre
- Docker Destop 

### Running path
Take a look for running path documentation in the docs folder 
````shell
docs\RunningPath.md
````

## Reliability Strategy 
This system guarantees resilience using: 
- Queue-based buffering 
- Retry mechanism 
- Timeout detection 
- Persistent transaction states
- Failure recovery

## Architectural decisions 
| Decisions | Reason |
| :---: | :-----: |
| Redis | Decouple processing from HTTP requests |
| Python | Bank Simulator |
| Async processing | Improve response time |
| TCP sockets | Required by bank API | 
| Retry strategy | Improve reliability |
| Fixed-width protocol | Bank requirement | 
| Consumer concurrency limit | Respect bank constraints |
| Structured logging | Better observability |

## Challenges Faced 

### Retry loops 
RabbitMQ initially retried failed messages indefinitely due to unhandled exceptions.
#### Solution:
- Added controlled retry handling
- Proper exception management

### TCP Debugging 
Socket communication required extensive logging and monitoring.
#### Solution:
- Dedicated TCP logs
- Structured logging strategy

### DTO/Data inconsistencies
Null values caused parsing failures during message generation.
#### Solution:
- Improved DTO validation
- Better field consistency

## Perfomance Results 

| Scenario | Result | 
| :---: | :-----: |
| Concurrent requests | Supported | 
| User response time | < 1 second| 
| Retry recovery | Successful | 
| Queue buffering | Successful | 
| Timeout handling | Successful | 

## Conclusion 
This project demonstrates how important is for an enterprise-grade distributed systems be designed to integrate with legacy banking systems while maintaining:
- High performance
- Scalability
- Reliability
- Maintainability

## Possible future improvements
- Dockerized full environment(actual docker contenerized structure in Redis and PostgreSql, dockerfile configuration in each application for a future implementation)
- Kubernetes deployment
- Distributed tracing
- Metrics with Prometheus/Grafana
- Dead Letter Queues
- Circuit Breaker pattern
- Authentication and authorization
