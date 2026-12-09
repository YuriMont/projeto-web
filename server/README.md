# Agenda server

Serviço backend da Agenda, construído com Spring Boot 3.4, Java 21, Spring Data JPA e H2 em memória. O serviço expõe os recursos de compromissos e tarefas para o diretório `../web`.

## Executar

Na raiz do monorepo:

```bash
cd server
./mvnw spring-boot:run
```

- API: `http://localhost:8081`
- Scalar: `http://localhost:8081/scalar`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Console H2: `http://localhost:8081/h2-console` (`jdbc:h2:mem:agendadb`, usuário `sa`, senha vazia)

O CORS permite o frontend local servido em `localhost:5500` ou `localhost:5173`.

## Endpoints

### Compromissos (`/api/compromissos`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/compromissos` | Lista compromissos; aceita `inicio` e `fim` em ISO-8601 |
| `GET` | `/api/compromissos/{id}` | Busca por ID |
| `POST` | `/api/compromissos` | Cria com `titulo` e `inicio` obrigatórios |
| `PUT` | `/api/compromissos/{id}` | Atualiza um compromisso |
| `DELETE` | `/api/compromissos/{id}` | Exclui um compromisso |

### Tarefas (`/api/tarefas`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/tarefas` | Lista tarefas; aceita `status=PENDENTE`, `EM_ANDAMENTO` ou `CONCLUIDA` |
| `GET` | `/api/tarefas/{id}` | Busca por ID |
| `POST` | `/api/tarefas` | Cria uma tarefa; `status` começa como `PENDENTE` |
| `PUT` | `/api/tarefas/{id}` | Atualiza uma tarefa |
| `DELETE` | `/api/tarefas/{id}` | Exclui uma tarefa |
