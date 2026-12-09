# Agenda

Monorepo de uma agenda pessoal com API REST em Spring Boot e uma interface web em HTML, CSS e JavaScript puros.

## Estrutura

```text
agenda-spring/
├── server/   # API Spring Boot, persistência H2 e documentação OpenAPI/Scalar
└── web/      # Interface estática sem framework ou dependência de build
```

A separação mantém as responsabilidades independentes. O `server` não depende da implementação visual e o `web` conversa com a API apenas por HTTP, usando os contratos dos endpoints REST.

## Requisitos

- Java 21
- Maven 3.9+ ou o Maven Wrapper incluído em `server/mvnw`
- Python 3, opcional, apenas para servir os arquivos estáticos do `web`

## Executar localmente

Abra dois terminais na raiz do projeto.

### 1. Iniciar o server

```bash
cd server
./mvnw spring-boot:run
```

A API ficará disponível em `http://localhost:8081`. O banco H2 é criado em memória e seus dados são reiniciados quando o servidor é encerrado.

### 2. Iniciar o web

```bash
cd web
python3 -m http.server 5500
```

Abra `http://localhost:5500` no navegador. A interface usa `http://localhost:8081` por padrão e já está autorizada no CORS do server.

Para apontar a interface para outro endereço sem alterar código, execute no console do navegador antes de recarregar:

```js
localStorage.setItem('agenda-api-url', 'http://localhost:8081')
```

## Funcionalidades

A interface lista compromissos e tarefas, mostra um resumo da agenda, filtra tarefas por status e permite criar, editar, concluir e excluir itens. O frontend não usa npm, bundler ou framework.

### Server

- `GET|POST|PUT|DELETE /api/compromissos`
- `GET|POST|PUT|DELETE /api/tarefas`
- `GET /v3/api-docs`
- `GET /scalar`
- `GET /h2-console`

Consulte [`server/README.md`](server/README.md) para os campos de cada recurso e exemplos JSON.

## Verificação

Execute os testes do Spring com:

```bash
cd server
./mvnw test
```

O teste de documentação valida a geração do OpenAPI e o acesso à página Scalar.
