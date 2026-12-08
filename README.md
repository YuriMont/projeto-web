# Agenda API

API REST para gerenciamento de compromissos e tarefas, construída com Spring Boot 3, Java 21, H2 em memória e documentação interativa com **Scalar**.

## Executar

```bash
./mvnw spring-boot:run
```

- **API:** `http://localhost:8081`
- **Documentação (Scalar):** `http://localhost:8081/scalar`
- **OpenAPI JSON:** `http://localhost:8081/v3/api-docs`
- **Console H2:** `http://localhost:8081/h2-console` (`jdbc:h2:mem:agendadb`, usuário `sa`, senha em branco)

## Endpoints

### Compromissos (`/api/compromissos`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/compromissos` | Lista compromissos (filtro opcional: `?inicio=<ISO-8601>&fim=<ISO-8601>`) |
| `GET` | `/api/compromissos/{id}` | Busca compromisso por ID |
| `POST` | `/api/compromissos` | Cria compromisso (`titulo` e `inicio` obrigatórios) |
| `PUT` | `/api/compromissos/{id}` | Atualiza compromisso |
| `DELETE` | `/api/compromissos/{id}` | Exclui compromisso |

```json
{
  "titulo": "Reunião de alinhamento",
  "descricao": "Definir entregas da semana",
  "inicio": "2026-12-08T09:00:00",
  "fim": "2026-12-08T10:00:00",
  "local": "Sala 2"
}
```

### Tarefas (`/api/tarefas`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/tarefas` | Lista tarefas (filtro opcional: `?status=PENDENTE\|EM_ANDAMENTO\|CONCLUIDA`) |
| `GET` | `/api/tarefas/{id}` | Busca tarefa por ID |
| `POST` | `/api/tarefas` | Cria tarefa (`titulo` obrigatório; `status` padrão: `PENDENTE`) |
| `PUT` | `/api/tarefas/{id}` | Atualiza tarefa |
| `DELETE` | `/api/tarefas/{id}` | Exclui tarefa |

```json
{
  "titulo": "Estudar Spring Boot",
  "descricao": "Criar uma API REST",
  "prazo": "2026-12-15",
  "status": "PENDENTE"
}
```
