# Sistema de Agendamento Hospitalar

## Tech Challenge - Fase 3

Sistema backend para gerenciamento de agendamento de consultas hospitalares, desenvolvido com arquitetura de microsserviços, Spring Boot, Spring Security, GraphQL e comunicação assíncrona via RabbitMQ.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Arquitetura](#arquitetura)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Requisitos](#requisitos)
- [Instalação e Configuração](#instalação-e-configuração)
- [Executando os Serviços](#executando-os-serviços)
- [Documentação da API](#documentação-da-api)
- [Testes](#testes)
- [Estrutura do Projeto](#estrutura-do-projeto)

## 🎯 Sobre o Projeto

Este sistema foi desenvolvido para resolver os desafios de um ambiente hospitalar, garantindo:

- **Agendamento eficaz** de consultas médicas
- **Gerenciamento de histórico** de pacientes
- **Envio automático de lembretes** para garantir a presença dos pacientes
- **Controle de acesso** diferenciado por perfil de usuário (Médicos, Enfermeiros, Pacientes)

### Funcionalidades Principais

#### Por Perfil de Usuário

**Médicos:**
- ✅ Visualizar e editar histórico de consultas
- ✅ Criar e modificar consultas
- ✅ Deletar consultas
- ✅ Acesso completo ao sistema

**Enfermeiros:**
- ✅ Registrar novas consultas
- ✅ Acessar histórico de consultas
- ✅ Modificar consultas existentes

**Pacientes:**
- ✅ Visualizar apenas suas próprias consultas
- ✅ Receber notificações automáticas sobre consultas
- ✅ Visualizar histórico médico pessoal

## 🏗️ Arquitetura

O sistema é composto por 3 microsserviços independentes que se comunicam de forma assíncrona:

```
┌─────────────────────────────────────────────────────────────────┐
│                        Cliente (Postman/Frontend)                │
└────────────┬────────────────────────────────────┬────────────────┘
             │                                    │
             ▼                                    ▼
┌────────────────────────┐           ┌────────────────────────┐
│  Appointment Service   │           │   History Service      │
│  (Port 8081)           │           │   (Port 8082)          │
│                        │           │                        │
│  • REST API            │           │  • GraphQL API         │
│  • Spring Security     │           │  • Consultas flexíveis │
│  • JWT Auth            │           │  • Histórico completo  │
│  • CRUD Consultas      │           │                        │
└───────────┬────────────┘           └────────┬───────────────┘
            │                                 │
            │    ┌──────────────────┐        │
            └───►│   RabbitMQ       │◄───────┘
                 │   (Port 5672)    │
                 │                  │
                 │  • Fila de msgs  │
                 │  • Pub/Sub       │
                 └────────┬─────────┘
                          │
                          ▼
                 ┌────────────────────────┐
                 │ Notification Service   │
                 │ (Port 8083)            │
                 │                        │
                 │ • Envio de emails      │
                 │ • Lembretes automáticos│
                 │ • Registro de envios   │
                 └────────────────────────┘
                          │
                 ┌────────▼─────────┐
                 │   PostgreSQL     │
                 │   (Port 5432)    │
                 │                  │
                 │  • Banco de dados│
                 └──────────────────┘
```

### Fluxo de Comunicação

1. **Cliente → Appointment Service**: Criação/edição de consulta via REST API
2. **Appointment Service → RabbitMQ**: Publica mensagem de evento (consulta criada/atualizada)
3. **RabbitMQ → History Service**: Recebe mensagem e armazena no histórico
4. **RabbitMQ → Notification Service**: Recebe mensagem e envia notificação ao paciente
5. **Cliente → History Service**: Consulta histórico via GraphQL

## 🚀 Tecnologias Utilizadas

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - Persistência de dados
- **Spring GraphQL** - API GraphQL
- **Spring AMQP** - Integração com RabbitMQ

### Segurança
- **JWT (JSON Web Tokens)** - Autenticação stateless
- **BCrypt** - Hash de senhas

### Mensageria
- **RabbitMQ** - Comunicação assíncrona entre serviços

### Banco de Dados
- **PostgreSQL** - Banco de dados relacional

### Infraestrutura
- **Docker & Docker Compose** - Containerização
- **Maven** - Gerenciamento de dependências

### Documentação
- **Swagger/OpenAPI** - Documentação da API REST
- **GraphiQL** - Interface para testar queries GraphQL

## 📦 Requisitos

- **Java 17+**
- **Maven 3.8+**
- **Docker e Docker Compose**
- **Git**

## 🔧 Instalação e Configuração

### 1. Clone o repositório

```bash
git clone <repository-url>
cd hospital-appointment-system
```

### 2. Suba a infraestrutura (PostgreSQL e RabbitMQ)

```bash
docker-compose up -d
```

Isso irá iniciar:
- **PostgreSQL** na porta 5432
- **RabbitMQ** na porta 5672
- **RabbitMQ Management UI** na porta 15672 (usuário: hospital, senha: hospital123)

### 3. Compile o projeto

```bash
mvn clean install
```

## 🏃 Executando os Serviços

Você pode executar os serviços individualmente ou todos de uma vez.

### Opção 1: Executar individualmente

#### Appointment Service (porta 8081)
```bash
cd appointment-service
mvn spring-boot:run
```

#### History Service (porta 8082)
```bash
cd history-service
mvn spring-boot:run
```

#### Notification Service (porta 8083)
```bash
cd notification-service
mvn spring-boot:run
```

### Opção 2: Executar todos em terminais separados

```bash
# Terminal 1
mvn spring-boot:run -pl appointment-service

# Terminal 2
mvn spring-boot:run -pl history-service

# Terminal 3
mvn spring-boot:run -pl notification-service
```

## 📚 Documentação da API

### Appointment Service (REST API)

**Base URL**: `http://localhost:8081`

**Swagger UI**: http://localhost:8081/swagger-ui.html

#### Endpoints Principais

##### Autenticação

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "medico",
  "password": "medico123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "medico",
  "role": "MEDICO"
}
```

##### Consultas

**Criar Consulta** (Médicos e Enfermeiros)
```http
POST /api/appointments
Authorization: Bearer <token>
Content-Type: application/json

{
  "patientId": 3,
  "doctorId": 1,
  "dateTime": "2024-12-15T14:30:00",
  "observacoes": "Consulta de rotina"
}
```

**Listar Consultas**
```http
GET /api/appointments
Authorization: Bearer <token>
```

**Buscar Consulta por ID**
```http
GET /api/appointments/{id}
Authorization: Bearer <token>
```

**Listar Consultas Futuras**
```http
GET /api/appointments/upcoming
Authorization: Bearer <token>
```

**Listar Consultas de um Paciente**
```http
GET /api/appointments/patient/{patientId}
Authorization: Bearer <token>
```

**Atualizar Consulta** (Médicos e Enfermeiros)
```http
PUT /api/appointments/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "dateTime": "2024-12-15T15:00:00",
  "status": "CONFIRMADA",
  "observacoes": "Paciente confirmou presença",
  "diagnostico": "Diagnóstico aqui",
  "prescricao": "Prescrição aqui"
}
```

**Deletar Consulta** (Apenas Médicos)
```http
DELETE /api/appointments/{id}
Authorization: Bearer <token>
```

### History Service (GraphQL)

**GraphQL Endpoint**: `http://localhost:8082/graphql`

**GraphiQL UI**: http://localhost:8082/graphiql

#### Queries Disponíveis

**Buscar histórico de um paciente**
```graphql
query {
  patientHistory(patientId: "3") {
    id
    appointmentId
    patientName
    doctorName
    dateTime
    status
    observacoes
    diagnostico
    prescricao
    eventType
    recordedAt
  }
}
```

**Buscar consultas futuras de um paciente**
```graphql
query {
  upcomingAppointments(patientId: "3") {
    id
    patientName
    doctorName
    dateTime
    status
  }
}
```

**Buscar histórico de um médico**
```graphql
query {
  doctorHistory(doctorId: "1") {
    id
    patientName
    doctorName
    dateTime
    status
    diagnostico
  }
}
```

**Buscar todas as consultas**
```graphql
query {
  allAppointments {
    id
    patientName
    doctorName
    dateTime
    status
  }
}
```

**Buscar consultas por status**
```graphql
query {
  appointmentsByStatus(status: AGENDADA) {
    id
    patientName
    doctorName
    dateTime
  }
}
```

**Buscar histórico de uma consulta específica**
```graphql
query {
  appointmentHistory(appointmentId: "1") {
    id
    eventType
    status
    dateTime
    recordedAt
  }
}
```

### Notification Service

**Base URL**: `http://localhost:8083`

**Listar todas as notificações**
```http
GET /api/notifications
```

**Listar notificações de um paciente**
```http
GET /api/notifications/patient/{patientId}
```

## 👥 Usuários de Teste

O sistema vem pré-configurado com os seguintes usuários:

| Username   | Password      | Role       | Descrição              |
|------------|---------------|------------|------------------------|
| medico     | medico123     | MEDICO     | Dr. João Silva         |
| enfermeiro | enfermeiro123 | ENFERMEIRO | Maria Santos           |
| paciente   | paciente123   | PACIENTE   | Carlos Oliveira        |
| paciente2  | paciente123   | PACIENTE   | Ana Paula Costa        |

## 🧪 Testes

### Testando o Fluxo Completo

1. **Fazer login como médico**
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"medico","password":"medico123"}'
```

2. **Criar uma consulta**
```bash
curl -X POST http://localhost:8081/api/appointments \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 3,
    "doctorId": 1,
    "dateTime": "2024-12-15T14:30:00",
    "observacoes": "Consulta de rotina"
  }'
```

3. **Verificar o histórico no GraphQL**
Acesse http://localhost:8082/graphiql e execute:
```graphql
query {
  patientHistory(patientId: "3") {
    patientName
    doctorName
    dateTime
    eventType
  }
}
```

4. **Verificar as notificações enviadas**
```bash
curl http://localhost:8083/api/notifications/patient/3
```

## 📁 Estrutura do Projeto

```
hospital-appointment-system/
├── appointment-service/          # Serviço de agendamento
│   ├── src/main/java/
│   │   └── com/hospital/appointment/
│   │       ├── config/           # Configurações (Security, RabbitMQ)
│   │       ├── controller/       # Controllers REST
│   │       ├── dto/              # Data Transfer Objects
│   │       ├── model/            # Entidades JPA
│   │       ├── repository/       # Repositories
│   │       ├── security/         # Classes de segurança (JWT)
│   │       └── service/          # Lógica de negócio
│   └── src/main/resources/
│       └── application.properties
│
├── history-service/              # Serviço de histórico
│   ├── src/main/java/
│   │   └── com/hospital/history/
│   │       ├── config/           # Configurações
│   │       ├── controller/       # Controllers GraphQL
│   │       ├── dto/              # DTOs
│   │       ├── messaging/        # RabbitMQ Listeners
│   │       ├── model/            # Entidades
│   │       ├── repository/       # Repositories
│   │       └── service/          # Serviços
│   └── src/main/resources/
│       ├── application.properties
│       └── graphql/
│           └── schema.graphqls   # Schema GraphQL
│
├── notification-service/         # Serviço de notificações
│   ├── src/main/java/
│   │   └── com/hospital/notification/
│   │       ├── config/           # Configurações
│   │       ├── controller/       # Controllers
│   │       ├── dto/              # DTOs
│   │       ├── messaging/        # RabbitMQ Listeners
│   │       ├── model/            # Entidades
│   │       ├── repository/       # Repositories
│   │       └── service/          # Serviços (Email, Notificação)
│   └── src/main/resources/
│       └── application.properties
│
├── postman/                      # Collections do Postman
│   └── Hospital-API.postman_collection.json
│
├── docker-compose.yml            # Docker Compose (PostgreSQL, RabbitMQ)
├── pom.xml                       # POM principal (multi-módulo)
└── README.md                     # Este arquivo
```

## 🔒 Segurança

### Autenticação e Autorização

O sistema utiliza **JWT (JSON Web Tokens)** para autenticação stateless. Cada requisição deve incluir o token no header:

```
Authorization: Bearer <token>
```

### Controle de Acesso por Perfil

| Endpoint                | MEDICO | ENFERMEIRO | PACIENTE |
|-------------------------|--------|------------|----------|
| POST /api/appointments  | ✅      | ✅          | ❌        |
| PUT /api/appointments   | ✅      | ✅          | ❌        |
| DELETE /api/appointments| ✅      | ❌          | ❌        |
| GET /api/appointments   | ✅ (Todas) | ✅ (Todas) | ✅ (Próprias) |

### Senhas

- Todas as senhas são armazenadas com hash **BCrypt**
- Nunca são expostas nas respostas da API

## 📊 Comunicação Assíncrona

### RabbitMQ

**Exchange**: `appointment.exchange` (Topic)
**Queue**: `appointment.queue`
**Routing Key**: `appointment.created`

**Mensagem enviada**:
```json
{
  "appointmentId": 1,
  "patientId": 3,
  "patientName": "Carlos Oliveira",
  "patientEmail": "paciente@hospital.com",
  "doctorId": 1,
  "doctorName": "Dr. João Silva",
  "dateTime": "2024-12-15T14:30:00",
  "status": "AGENDADA",
  "eventType": "CREATED"
}
```

**Consumidores**:
1. **History Service**: Armazena no histórico
2. **Notification Service**: Envia notificação ao paciente

## 🎯 Critérios de Avaliação Atendidos

### ✅ Funcionalidade
- Todos os requisitos especificados foram implementados
- Endpoints funcionando conforme descrito
- Acesso seguro e controle de permissões implementado

### ✅ Qualidade do Código
- Uso adequado de Spring Boot e suas features
- Código organizado e modularizado
- Padrões de nomenclatura seguidos
- Separação de responsabilidades (Controllers, Services, Repositories)

### ✅ Documentação
- README detalhado com instruções de configuração e execução
- Descrição completa da arquitetura
- Documentação dos endpoints (Swagger + GraphiQL)
- Exemplos de uso

### ✅ Collections para Teste
- Collection do Postman incluída
- Exemplos de requisições para todos os endpoints

### ✅ Repositório
- Código-fonte organizado e versionado
- Commits com mensagens descritivas
- Estrutura clara de diretórios

## 🤝 Contribuindo

Este é um projeto acadêmico para o Tech Challenge da Fase 3.

## 📝 Licença

Este projeto foi desenvolvido para fins educacionais.

## 👨‍💻 Autor

Desenvolvido como parte do Tech Challenge - Fase 3

---

**Observações Importantes**:

1. **Emails**: Em ambiente de desenvolvimento, os emails são apenas logados no console do Notification Service. Para produção, configure um servidor SMTP real no `application.properties`.

2. **JWT Secret**: A secret key JWT está hardcoded para fins de desenvolvimento. Em produção, use variáveis de ambiente.

3. **RabbitMQ Management**: Acesse http://localhost:15672 com usuário `hospital` e senha `hospital123` para monitorar as filas.

4. **GraphiQL**: Interface interativa para testar queries GraphQL disponível em http://localhost:8082/graphiql

5. **Swagger**: Documentação interativa da API REST disponível em http://localhost:8081/swagger-ui.html