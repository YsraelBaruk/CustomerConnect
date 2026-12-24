# Customer Connect API

API REST para gerenciamento de clientes. Permite cadastrar, consultar, atualizar e excluir clientes, com listagem paginada, ordenação e filtros por CPF e e-mail.

![Java](https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

## Sobre o projeto

O Customer Connect é uma API REST para gestão de clientes. O sistema expõe endpoints CRUD (Create, Read, Update e Delete) sobre uma base relacional, permitindo manter nome, CPF, e-mail e telefone de cada cliente.

A aplicação segue uma arquitetura em camadas (`controller`, `service`, `repository`), utiliza Spring Data JPA/Hibernate para persistência e MySQL como banco de dados. O projeto também inclui documentação interativa das requisições e um ambiente Docker capaz de subir a API e o banco com um único comando.

## Funcionalidades

- [x] Cadastro de clientes com CPF e e-mail únicos
- [x] Busca de cliente por ID
- [x] Listagem paginada de clientes
- [x] Ordenação por data de criação (`asc` ou `desc`)
- [x] Filtros por CPF, por e-mail ou por ambos
- [x] Atualização parcial de nome, e-mail e telefone
- [x] Exclusão de clientes
- [x] Documentação interativa das requisições em [`documentation.html`](documentation.html)
- [x] Execução da API e do banco com Docker Compose

## Tecnologias utilizadas

- **Java 25:** Linguagem principal da aplicação.
- **Spring Boot 4.2.1:** Framework base, com Spring Web MVC para a API REST.
- **Spring Data JPA / Hibernate:** Mapeamento objeto-relacional e acesso a dados.
- **MySQL:** Banco de dados relacional.
- **Maven:** Gerenciamento de dependências e build, usando o Maven Wrapper (`mvnw`).
- **Docker e Docker Compose:** Build em duas etapas e orquestração da API com o MySQL.
- **Bruno / OpenCollection:** Documentação interativa das requisições em `documentation.html`.

## Modelagem das entidades

### Customer (`tb_customer`)

Representa um cliente cadastrado no sistema.

| Campo | Coluna | Tipo | Descrição |
|-------|--------|------|-----------|
| id | customer_id | Long | Identificador único, gerado automaticamente |
| name | full_name | String | Nome completo, obrigatório |
| cpf | cpf | String | CPF, obrigatório e único |
| email | email | String | E-mail, obrigatório e único |
| phoneNumber | phone_number | String | Telefone, obrigatório |
| createdAt | created_at | LocalDateTime | Data de criação, preenchida automaticamente |
| updatedAt | updated_at | LocalDateTime | Data da última atualização, preenchida automaticamente |

A tabela é criada e atualizada pelo Hibernate conforme o mapeamento da entidade (`spring.jpa.hibernate.ddl-auto=update`).

## Endpoints

URL base: `http://localhost:8080`

| Método | Endpoint | Descrição | Respostas |
|--------|----------|-----------|-----------|
| POST | `/customers` | Cadastrar cliente | 201 |
| GET | `/customers` | Listar clientes com paginação e filtros | 200 |
| GET | `/customers/{customerId}` | Buscar cliente por ID | 200, 404 |
| PUT | `/customers/{customerId}` | Atualizar parcialmente um cliente | 204, 404 |
| DELETE | `/customers/{customerId}` | Excluir cliente | 204, 404 |

### Parâmetros de listagem (`GET /customers`)

| Parâmetro | Padrão | Descrição |
|-----------|--------|-----------|
| page | `0` | Número da página (base zero) |
| pageSize | `10` | Quantidade de itens por página |
| orderBy | `desc` | Ordem por `createdAt`: `asc` ou `desc` |
| cpf | — | Filtra por CPF exato |
| email | — | Filtra por e-mail exato |

Os filtros `cpf` e `email` são opcionais e podem ser combinados. A resposta segue o formato:

```json
{
  "data": [
    {
      "id": 1,
      "name": "João",
      "cpf": "1234-1234",
      "email": "joao@hotmail.com",
      "phoneNumber": "19 123456789",
      "createdAt": "2026-12-23T22:55:00",
      "updatedAt": "2026-12-23T22:55:00"
    }
  ],
  "pagination": {
    "page": 0,
    "pageSize": 10,
    "totalElements": 1,
    "totalPage": 1
  }
}
```

### Cadastrar cliente

`POST /customers`

**Request Body:**

```json
{
  "name": "João",
  "cpf": "1234-1234",
  "email": "joao@hotmail.com",
  "phoneNumber": "19 123456789"
}
```

**Response — 201 Created:** corpo vazio e cabeçalho `Location: /customers/{customerId}`.

### Buscar cliente por ID

`GET /customers/{customerId}`

Retorna `200 OK` com o cliente no formato do item de `data` acima, ou `404 Not Found` se o cliente não existir.

### Atualizar cliente

`PUT /customers/{customerId}`

A atualização é parcial: apenas os campos enviados com texto são alterados. O CPF não pode ser alterado por este endpoint.

**Request Body (exemplo):**

```json
{
  "phoneNumber": "19 987654321"
}
```

**Response — 204 No Content:** atualização concluída, sem corpo. Retorna `404 Not Found` se o cliente não existir.

### Excluir cliente

`DELETE /customers/{customerId}`

**Response — 204 No Content:** cliente excluído, sem corpo. Retorna `404 Not Found` se o cliente não existir.

### Códigos HTTP

| Código | Significado |
|--------|-------------|
| 200 | Requisição realizada com sucesso |
| 201 | Cliente criado |
| 204 | Operação concluída sem conteúdo |
| 404 | Cliente não encontrado |
| 500 | Erro interno, incluindo CPF/e-mail duplicado ou dados obrigatórios ausentes |

## Documentação interativa (`documentation.html`)

O arquivo [`documentation.html`](documentation.html) na raiz do repositório contém uma página do Bruno API Docs com a collection Customer Connect pronta para executar as requisições pelo navegador.

1. Suba a aplicação (veja [Como executar](#como-executar)); a API precisa estar disponível em `http://localhost:8080`.
2. Abra o arquivo `documentation.html` no navegador (basta dar dois cliques ou executar `xdg-open documentation.html` no Linux).
3. Selecione uma requisição na barra lateral, clique em **Try** e depois em **Send**.

As URLs da collection já apontam para `http://localhost:8080/customers`. A página carrega os scripts do Bruno via CDN, portanto é necessário acesso à internet. A API habilita CORS para que o navegador consiga executar as requisições a partir da página. As requisições de busca, atualização e exclusão usam o ID `1`; crie um cliente e ajuste o ID na URL caso ele não exista.

## Pré-requisitos

### Com Docker (recomendado)

- Docker
- Docker Compose

Não é necessário ter Java ou Maven instalados na máquina.

### Execução local

- Java 25
- Git
- MySQL acessível em `localhost:3306` (pode ser o container do Docker Compose)

O Maven Wrapper (`mvnw`) já está incluído no repositório, então não é preciso instalar o Maven.

## Como executar

### 1. Clonar o repositório

```bash
git clone https://github.com/YsraelBaruk/CustomerConnect.git
```

### 2. Acessar o diretório

```bash
cd CustomerConnect
```

### 3. Executar com Docker

O `Dockerfile` usa um build multi-stage: compila a aplicação com Maven e JDK 25 e gera a imagem final apenas com o JRE 25. O Docker Compose sobe o MySQL e a API, aguardando o banco ficar saudável antes de iniciar a aplicação.

```bash
docker compose -f docker/docker-compose.yml up --build
```

A API estará disponível em:

http://localhost:8080/customers

Para encerrar, pressione `Ctrl+C` ou execute:

```bash
docker compose -f docker/docker-compose.yml down
```

As portas `3306` e `8080` precisam estar livres na máquina. As credenciais usadas pelo Compose são apenas para desenvolvimento local.

### 3. Alternativa: executar localmente

Suba apenas o MySQL pelo Docker Compose:

```bash
docker compose -f docker/docker-compose.yml up -d mysql
```

As credenciais padrão em `src/main/resources/application.properties` já correspondem ao container (`customerconnectdb`, usuário `myuser`). Em seguida, inicie a aplicação:

```bash
./mvnw spring-boot:run
```

No Windows, use:

```bash
mvnw.cmd spring-boot:run
```

A API estará disponível em http://localhost:8080/customers.

## Como testar as requisições

### Pela documentação interativa

Use o [`documentation.html`](#documentação-interativa-documentationhtml) com a aplicação em execução, selecionando a requisição desejada e clicando em **Try → Send**.

### Com cURL

Criar um cliente:

```bash
curl -i -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João",
    "cpf": "1234-1234",
    "email": "joao@hotmail.com",
    "phoneNumber": "19 123456789"
  }'
```

Listar clientes:

```bash
curl "http://localhost:8080/customers?page=0&pageSize=10&orderBy=desc"
```

Filtrar por e-mail:

```bash
curl "http://localhost:8080/customers?email=joao@hotmail.com"
```

Buscar cliente por ID:

```bash
curl http://localhost:8080/customers/1
```

Atualizar o telefone:

```bash
curl -X PUT http://localhost:8080/customers/1 \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "19 987654321"
  }'
```

Excluir um cliente:

```bash
curl -X DELETE http://localhost:8080/customers/1
```

## Estrutura do projeto

```text
.
├── docker/
│   └── docker-compose.yml
├── src/
│   ├── main/
│   │   ├── java/com/buildrun/customerConnect/
│   │   │   ├── controller/
│   │   │   │   └── dto/
│   │   │   ├── entity/
│   │   │   │   └── CustomerEntity.java
│   │   │   ├── repository/
│   │   │   │   └── CustomerRepository.java
│   │   │   ├── service/
│   │   │   │   └── CustomerService.java
│   │   │   └── CustomerConnectApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/buildrun/customerConnect/
│           └── CustomerConnectApplicationTests.java
├── .dockerignore
├── documentation.html
├── Dockerfile
├── LICENSE
├── pom.xml
├── README.md
├── mvnw
└── mvnw.cmd
```

| Camada | Responsabilidade |
|--------|------------------|
| Controller | Recebimento das requisições HTTP e definição dos endpoints |
| Service | Regras de negócio, filtros e atualização parcial |
| Repository | Acesso aos dados via Spring Data JPA |
| Entity | Mapeamento da tabela `tb_customer` |
| DTO | Contratos de entrada e saída da API |

## Decisões arquiteturais

### Arquitetura em camadas

A separação entre controller, service, repository, entity e DTO isola o contrato HTTP, as regras de negócio e a persistência, facilitando manutenção e evolução.

### MySQL com Spring Data JPA

O MySQL foi adotado como banco relacional para garantir unicidade de CPF e e-mail e integridade dos dados. O schema é atualizado pelo Hibernate durante o desenvolvimento; em produção, o recomendado é substituir `ddl-auto=update` por migrações versionadas.

### Docker multi-stage

O build em duas etapas mantém as ferramentas de compilação (Maven e JDK) fora da imagem final, que executa apenas o JRE. Assim, qualquer pessoa com Docker consegue testar a API sem instalar Java.

## Licença

Este projeto está licenciado sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais informações.

## Autor

Desenvolvido por Israel Baruque.

- GitHub: https://github.com/YsraelBaruk
