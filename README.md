# 🗓️ BFF Agendador de Tarefas

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![OpenFeign](https://img.shields.io/badge/Spring_Cloud-OpenFeign-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

O **BFF (Backend for Frontend)** é a **porta de entrada única** do sistema **Agendador de Tarefas**, uma aplicação em **arquitetura de microsserviços** em que o usuário cadastra tarefas e recebe **lembretes por e-mail** antes do horário marcado.

O cliente fala só com o BFF. O BFF repassa cada chamada para o microsserviço certo com **OpenFeign** e também roda um **agendamento automático** (`@Scheduled`), que procura as tarefas da próxima hora e dispara as notificações.

> 📌 **Este é o repositório principal do sistema.** Aqui estão a visão geral, o Docker Compose que sobe tudo e o passo a passo para testar. Cada microsserviço tem o seu próprio README com os detalhes.

---

## 🧩 Arquitetura

```mermaid
flowchart TB
    C[👤 Cliente / Swagger UI] --> BFF

    subgraph BFF_BOX[" "]
        BFF[BFF Agendador de Tarefas<br/>:8083]
        CRON[⏰ CronService<br/>a cada 5 min]
    end

    BFF -- OpenFeign --> U[Usuário<br/>:8080]
    BFF -- OpenFeign --> T[Agendador de Tarefas<br/>:8081]
    CRON -- OpenFeign --> N[Notificação<br/>:8082]
    CRON --> T
    T -. valida token .-> U

    U --> PG[(PostgreSQL)]
    T --> M[(MongoDB)]
    N -- SMTP --> E[📬 E-mail do usuário]

    style BFF fill:#6DB33F,color:#fff
    style CRON fill:#6DB33F,color:#fff
```

| Serviço | Porta | Responsabilidade | Banco |
|---|:---:|---|---|
| **[bff-agendador-tarefas](https://github.com/leonardo-righeto/bff-agendador-tarefas)** (este) | 8083 | Porta de entrada, documentação Swagger e agendamento das notificações | — |
| [usuario](https://github.com/leonardo-righeto/usuario) | 8080 | Cadastro de usuários, endereços e telefones; login com JWT | PostgreSQL |
| [agendador-tarefas](https://github.com/leonardo-righeto/agendador-tarefas) | 8081 | CRUD de tarefas e status de notificação | MongoDB |
| [notificacao](https://github.com/leonardo-righeto/notificacao) | 8082 | Envio dos e-mails de lembrete (Thymeleaf + SMTP) | — |

---

## ⏰ Como funcionam os lembretes

A cada **5 minutos** o BFF executa sozinho este ciclo:

```mermaid
flowchart LR
    A(["⏰ A cada<br/>5 minutos"]) --> B["1 · Login<br/>usuário técnico"]
    B --> C["2 · Busca tarefas<br/>pendentes da<br/>próxima hora"]
    C --> D{"Achou<br/>alguma?"}
    D -- Sim --> E["3 · Envia o<br/>e-mail de lembrete"]
    E --> F["4 · Marca como<br/>NOTIFICADO"]
    D -- Não --> G(["Espera o<br/>próximo ciclo"])
    F --> G
```

| Etapa | Serviço chamado | Chamada |
|:---:|---|---|
| 1 | Usuário | `POST /usuarios/login` |
| 2 | Agendador de Tarefas | `GET /tarefas/eventos` |
| 3 | Notificação | `POST /email` |
| 4 | Agendador de Tarefas | `PATCH /tarefas?status=NOTIFICADO` |

A etapa 4 garante que o mesmo lembrete **não seja enviado duas vezes**. A frequência vem de `cron.horario` e pode ser alterada pela variável `CRON_HORARIO`.

---

## ✨ Funcionalidades

- **Gateway único** para usuários e tarefas: o cliente não precisa saber onde cada serviço está
- **Documentação interativa com Swagger / OpenAPI**, com suporte a autenticação Bearer
- **Agendamento automático** de notificações com `@Scheduled` e expressão cron configurável
- **Tradução de erros entre serviços** com um `ErrorDecoder` do Feign: respostas 401, 403 e 409 viram exceções de negócio
- **Tratamento global de exceções**
- DTOs separados para **entrada** (`dto/in`) e **saída** (`dto/out`)
- **Docker Compose** que sobe os 4 microsserviços, o PostgreSQL e o MongoDB

---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Spring Web MVC) |
| Comunicação entre serviços | Spring Cloud OpenFeign + Feign HC5 |
| Documentação | springdoc-openapi (Swagger UI) |
| Agendamento | Spring Scheduling (`@Scheduled` + cron) |
| Produtividade | Lombok |
| Build | Maven |
| Infra | Docker + Docker Compose |
| CI | GitHub Actions |

---

## 📁 Estrutura do projeto

```
src/main/java/com/leonardorigheto/bffagendador_arefas
├── controller/            # UsuarioController, TarefasController, GlobalExceptionHandler
├── business/              # UsuarioService, TarefasService, EmailService, CronService
│   ├── dto/in/            # DTOs de requisição
│   ├── dto/out/           # DTOs de resposta
│   └── enums/             # StatusNotificacaoEnum
└── infrastructure/
    ├── client/            # UsuarioClient, TarefasClient, EmailClient (OpenFeign)
    │   └── config/        # FeignConfig + FeignError (ErrorDecoder)
    ├── security/          # Esquema de segurança Bearer para o Swagger
    └── exceptions/        # Business, Conflict, ResourceNotFound, Unauthorized
```

---

## 🔌 Endpoints

Base URL: `http://localhost:8083`

📖 **Documentação interativa:** `http://localhost:8083/swagger-ui/index.html`

### Usuários

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/usuarios` | Cria um usuário |
| `POST` | `/usuarios/login` | Faz login e devolve o token `Bearer` |
| `GET` | `/usuarios?email={email}` | Busca os dados de um usuário |
| `PUT` | `/usuarios` | Atualiza os dados do usuário logado |
| `DELETE` | `/usuarios/{email}` | Remove um usuário |
| `POST` / `PUT` | `/usuarios/endereco` | Cadastra ou atualiza um endereço |
| `POST` / `PUT` | `/usuarios/telefone` | Cadastra ou atualiza um telefone |

### Tarefas

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/tarefas` | Cria uma tarefa |
| `GET` | `/tarefas` | Lista as tarefas do usuário logado |
| `GET` | `/tarefas/eventos?dataInicial=...&dataFinal=...` | Lista as tarefas pendentes no período |
| `PUT` | `/tarefas?id={id}` | Atualiza uma tarefa |
| `PATCH` | `/tarefas?status={status}&id={id}` | Altera o status de notificação |
| `DELETE` | `/tarefas?id={id}` | Exclui uma tarefa |

Nas rotas protegidas, envie o header `Authorization: Bearer <token>`.

---

## ▶️ Como rodar o sistema completo

### Pré-requisitos
- Docker e Docker Compose
- Os 4 repositórios clonados **lado a lado** na mesma pasta:

```bash
git clone https://github.com/leonardo-righeto/bff-agendador-tarefas.git
git clone https://github.com/leonardo-righeto/usuario.git
git clone https://github.com/leonardo-righeto/agendador-tarefas.git
git clone https://github.com/leonardo-righeto/notificacao.git
```

### Subindo tudo

```bash
cd bff-agendador-tarefas
docker compose up --build
```

Na primeira vez o build leva alguns minutos, porque o Gradle e o Maven baixam as dependências. Isso sobe:

| Container | Porta |
|---|---|
| bff-agendador-tarefas | 8083 |
| usuario | 8080 |
| agendador-tarefas | 8081 |
| notificacao | 8082 |
| PostgreSQL | 5433 |
| MongoDB | 27017 |

> Se você já tem um MongoDB instalado na máquina usando a porta `27017`, pare esse serviço ou troque a porta do `mongo` no `docker-compose.yml` (por exemplo `"27018:27017"`).

### Teste rápido

Com tudo no ar, dá para testar o fluxo inteiro pelo BFF:

```bash
# 1. Cadastrar um usuário
curl -X POST http://localhost:8083/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","email":"maria@email.com","senha":"minhaSenha123"}'

# 2. Fazer login (a resposta é o token: Bearer eyJ...)
curl -X POST http://localhost:8083/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@email.com","senha":"minhaSenha123"}'

# 3. Criar uma tarefa (troque <token> pelo token do passo 2, incluindo "Bearer ")
curl -X POST http://localhost:8083/tarefas \
  -H "Content-Type: application/json" \
  -H "Authorization: <token>" \
  -d '{"nomeTarefa":"Reunião com o time","descricao":"Revisar a sprint","dataEvento":"15-01-2027 14:30:00"}'

# 4. Listar as tarefas do usuário
curl http://localhost:8083/tarefas -H "Authorization: <token>"
```

As datas das tarefas usam o formato `dd-MM-yyyy HH:mm:ss`. Também dá para fazer tudo pelo Swagger em `http://localhost:8083/swagger-ui/index.html`.

### Ativando os lembretes por e-mail

O agendamento roda sozinho a cada 5 minutos, mas precisa de duas coisas para enviar os e-mails:

1. **O usuário técnico cadastrado.** O agendamento faz login com o e-mail e a senha definidos em `usuario.email` e `usuario.senha`. Cadastre esse usuário uma vez com `POST /usuarios`, usando os mesmos dados.
2. **As credenciais de e-mail no serviço de Notificação.** Acrescente no `docker-compose.yml`, no serviço `notificacao`:

```yaml
    environment:
      - SPRING_MAIL_USERNAME=seu-email@gmail.com
      - SPRING_MAIL_PASSWORD=sua-senha-de-app
      - ENVIO_EMAIL_REMETENTE=seu-email@gmail.com
      - ENVIO_EMAIL_NOMEREMETENTE=Agendador de Tarefas
```

No Gmail, use uma [senha de app](https://support.google.com/accounts/answer/185833), não a senha da conta.

### Rodando só o BFF

Com os outros 3 microsserviços já rodando:

```bash
./mvnw spring-boot:run
```

### Configuração

| Propriedade | Variável de ambiente | Descrição |
|---|---|---|
| `usuario.url` | `USUARIO_URL` | Endereço do microsserviço de Usuário |
| `agendador-tarefas.url` | `AGENDADOR_TAREFAS_URL` | Endereço do microsserviço de Tarefas |
| `notificacao.url` | `NOTIFICACAO_URL` | Endereço do microsserviço de Notificação |
| `cron.horario` | `CRON_HORARIO` | Frequência da busca por tarefas (padrão: a cada 5 min) |
| `usuario.email` / `usuario.senha` | `USUARIO_EMAIL` / `USUARIO_SENHA` | Usuário técnico usado pelo agendamento |

---

## 🔭 Próximos passos

- Rodar os containers no fuso `America/Sao_Paulo`, para o agendamento usar o mesmo horário das tarefas
- Criar o usuário técnico automaticamente quando o sistema sobe
- Não devolver o hash da senha nas respostas de usuário
- Responder `401` em vez de `404` para login e token inválidos
- Testes unitários com JUnit e Mockito nos services

---

## 📚 O que eu aprendi neste projeto

- Aplicar o padrão **Backend for Frontend** para esconder a complexidade dos microsserviços
- Orquestrar **vários serviços com OpenFeign** e tratar os erros deles com um `ErrorDecoder`
- Criar **tarefas agendadas** com `@Scheduled` e expressões cron
- **Documentar uma API** com Swagger / OpenAPI, incluindo autenticação JWT
- Subir uma arquitetura inteira, com dois bancos de dados diferentes, usando **Docker Compose**

---

## 👨‍💻 Autor

**Leonardo Righeto**, Desenvolvedor Back-End Java

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/leonardo-righeto/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/leonardo-righeto)
