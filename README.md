# Lab 10: Microservices with Eureka, API Gateway, Config Server and Ollama

| Module           | Port | Role                                             |
|------------------|------|--------------------------------------------------|
| config-server    | 8888 | Serves the `.yml` files in `config-repo/` from Git |
| eureka-server    | 8761 | Service discovery                                |
| api-gateway      | 8080 | Single entry point (`gateway-server-webflux`)    |
| customer-service | 8081 | Customers                                        |
| order-service    | 8082 | Orders; calls customer and product via Eureka    |
| product-service  | 8083 | Products (new)                                   |
| ai-service       | 8084 | Questions and answers with Ollama (new)          |

One MySQL database, `lab10db`. The dataset is in each service's `data.sql` and is loaded at startup.

## Requirements

JDK 17, MySQL on port 3306, [Ollama](https://ollama.com), Git.

## Run (PowerShell, from this folder)

```powershell
.\set-db-password.ps1   # once: encrypts your MySQL password and commits it
.\run-all.ps1           # builds and starts everything; downloads the model the first time
.\stop-all.ps1
```

Use `.\set-db-password.ps1 -Username name` if the MySQL user is not `root`.
If scripts are blocked, run `Set-ExecutionPolicy -Scope Process Bypass` first.
Logs are written to `logs/`.

## Try it

Sample requests are in `requests.http`.

```
http://localhost:8080/api/ai/ask?question=How many orders does customer 101 order?
http://localhost:8080/api/ai/ask?question=Who orders what?
```

The AI service reads the database, turns the rows into short facts and asks the model
(`qwen2.5:1.5b`) to answer from them. The response includes those facts, so each answer can be checked.

## Configuration and secrets

- All service settings are in `config-repo/`. The config server reads the **committed** version of the
  `lab-10-microservices` branch, so commit after changing a file.
- The database password is stored encrypted (`{cipher}...`). The key is in `config-server/secrets.yml`,
  which is not committed. On another machine, run `set-db-password.ps1` to create a new key and password.
