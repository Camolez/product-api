# Product API - Grupo Mateus

API REST para gerenciamento de produtos desenvolvida com Spring Boot 3.5.8, seguindo boas práticas de arquitetura e desenvolvimento.

## Índice

- [Visão Geral](#visão-geral)
- [Tecnologias e Versões](#tecnologias-e-versões)
- [Pré-requisitos](#pré-requisitos)
- [Instalação e Execução](#instalação-e-execução)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Endpoints da API](#endpoints-da-api)
- [Migração de Banco de Dados](#migração-de-banco-de-dados)
- [Testes](#testes)
- [Documentação da API](#documentação-da-api)
- [Padrões e Boas Práticas](#padrões-e-boas-práticas)
- [Contribuição](#contribuição)
- [Licença](#licença)

## Visão Geral

API RESTful completa para operações CRUD de produtos, desenvolvida com arquitetura em camadas, utilizando Spring Boot, Spring Data JPA, Flyway para migrações de banco de dados e OpenAPI para documentação.

## Tecnologias e Versões

- **Java**: 17
- **Spring Boot**: 3.5.8
- **Spring Data JPA**: 3.5.8
- **MapStruct**: 1.5.5.Final (mapeamento DTO-Entity)
- **Lombok**: 1.18.30 (via Spring Boot)
- **SpringDoc OpenAPI**: 2.8.14 (documentação Swagger)
- **Flyway**: 10.15.0 (migrações de banco)
- **H2 Database**: 2.2.224 (banco em memória para desenvolvimento)
- **Spring Boot Actuator**: 3.5.8 (monitoramento)
- **JUnit 5 & Mockito**: Para testes

## Pré-requisitos

- Java JDK 17+
- Maven 3.8+
- IDE (IntelliJ IDEA, Eclipse ou VS Code com extensões Java)
- Git (para controle de versão)

## Instalação e Execução

### 1. Clone o repositório
```bash
git clone https://github.com/Camolez/product-api.git
cd product-api

2. Compile o projeto
mvn clean compile

3. Execute a aplicação
mvn spring-boot:run

A aplicação estará disponível em: http://localhost:8080
```

## Estrutura do Projeto
```
src/main/java/br/com/grupomateus/product/
├── config/
│   └── SwaggerApiConfig.java           # Configuração OpenAPI/Swagger
├── controller/
│   └── ProductController.java          # Controlador REST
├── domain/
│   ├── dto/
│   │   ├── ErrorResponse.java          # Resposta padronizada de erro
│   │   ├── ProductRequestDTO.java      # DTO para criação/atualização
│   │   └── ProductResponseDTO.java     # DTO para resposta
│   ├── model/
│   │   └── Product.java                # Entidade JPA
│   └── exceptions/
│       ├── GlobalExceptionHandler.java # Handler global de exceções
│       ├── ProductNoContentException.java
│       └── ProductNotFoundException.java
├── infrastructure/dao/
│   ├── factory/
│   │   ├── GenericDAOFactory.java      # Factory para DAOs
│   │   ├── JpaDAOFactory.java          # Factory JPA
│   │   └── JpaDAOImpl.java             # Implementação JPA
│   └── GenericDAO.java                 # Interface DAO genérica
├── service/
│   ├── ProductService.java             # Interface do serviço
│   └── impl/
│       └── ProductServiceImpl.java     # Implementação do serviço
└── utils/
    └── ProductMapper.java              # Mapper MapStruct

src/main/resources/
├── db/migration/                       # Migrações Flyway
│   ├── V1_create_products_table.sql
│   ├── V2_insert_products.sql
│   └── V3_add_column_active.sql
├── static/
├── templates/
└── application.properties              # Configurações da aplicação

src/test/
└── java/br/com/grupomateus/product/
    ├── integration/
    │   └── ProductIntegrationTest.java # Testes de integração
    └── utils/
        └── ProductServiceImplTest.java # Testes unitários
```

## Endpoints da API

### Produtos

| Método | Endpoint | Descrição | Status Codes |
|-------|----------|-----------|--------------|
| GET | `/api/products` | Lista todos os produtos | 200 OK, 204 No Content |
| GET | `/api/products/{id}` | Obtém produto por ID | 200 OK, 404 Not Found |
| POST | `/api/products` | Cria novo produto | 201 Created, 400 Bad Request |
| PATCH | `/api/products/{id}` | Atualiza produto existente | 200 OK, 404 Not Found |
| DELETE | `/api/products/{id}` | Remove produto | 204 No Content, 404 Not Found |

## Exemplos de Requisições e Respostas

### Criar Produto (POST `/products`)

**Request**
```json
{
  "name": "Notebook Dell Inspiron",
  "description": "Notebook com processador i7, 16GB RAM, 512GB SSD",
  "price": 4599.99,
  "stockQuantity": 15
}
```
**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Notebook Dell Inspiron",
  "description": "Notebook com processador i7, 16GB RAM, 512GB SSD",
  "price": 4599.99,
  "stockQuantity": 15,
  "active": true,
  "createdAt": "2025-12-15T10:30:00Z",
  "updatedAt": "2025-12-15T10:30:00Z"
}
```
**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Notebook Dell Inspiron - Atualizado",
  "description": "Notebook com processador i7, 16GB RAM, 1TB SSD",
  "price": 4999.99,
  "stockQuantity": 20,
  "active": true,
  "createdAt": "2025-12-15T10:30:00Z",
  "updatedAt": "2025-12-15T11:45:00Z"
}
```
**Response (404 Not Found):**
```json
{
  "timestamp": "2025-12-15T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Produto com ID 999 não encontrado",
  "path": "/products/999"
}
```

## Migração de Banco de Dados

### Estrutura de Diretórios

**Descrição**
````
src/main/resources/db/migration/
├── V1__create_products_table.sql
├── V2__insert_sample_data.sql
└── V3__add_column_active.sql
````

### Migrações Aplicadas

- **V1**: Criação da tabela `products` com campos básicos (id, name, description, price, stock_quantity, created_at, updated_at)
- **V2**: Inserção de dados de exemplo para facilitar testes
- **V3**: Adição da coluna `active` (BOOLEAN, DEFAULT TRUE) para suporte a soft delete

### Executar Migrações Manualmente

Caso queira executar as migrações manualmente (útil em ambientes de desenvolvimento ou CI):

**Comando**
```bash
mvn flyway:migrate
```
**Saída esperada ao executar `mvn flyway:migrate` (sucesso):**

```
[INFO] Successfully validated 3 migrations
[INFO] Current version of schema "PUBLIC": v3
[INFO] Successfully applied 3 migrations to schema "PUBLIC" (execution time 00:00.xxxs)
```
## Testes

O projeto possui uma cobertura completa de testes, divididos em duas camadas principais, garantindo qualidade, confiabilidade e facilidade de manutenção.

### Testes Unitários
- **Foco**: `ProductServiceImpl`
- **Ferramentas**: JUnit 5 + Mockito
- **Objetivo**: Testar a lógica de negócio isoladamente, mockando dependências (DAO e Mapper)
- **Cenários cobertos**:
    - Criação de produto
    - Listagem com filtro de produtos ativos
    - Busca por ID (sucesso e exceções)
    - Update parcial
    - Soft delete (desativação)
    - Tratamento de produto inativo como "não encontrado"

### Testes de Integração
- **Classe**: `ProductIntegrationTest.java`
- **Ferramentas**: `@SpringBootTest` + `MockMvc`
- **Objetivo**: Testar a API completa, do controller até o banco H2 em memória
- **Cenários cobertos**:
    - Criação com status 201 e retorno do ID
    - Listagem (200 OK com itens / 204 No Content quando vazio)
    - Busca por ID (200 OK / 404 Not Found)
    - Update parcial (campos não enviados são mantidos)
    - Soft delete (204 No Content + produto desaparece da listagem e retorna 404)
    - Validação de campos obrigatórios (400 Bad Request)

### Como Executar os Testes

```bash
# Executar todos os testes
mvn test

# Executar apenas testes unitários
mvn test -Dtest=ProductServiceImplTest

# Executar apenas testes de integração
mvn test -Dtest=ProductIntegrationTest
``` 
## Documentação da API

A documentação completa da API é gerada automaticamente utilizando **SpringDoc OpenAPI** e está disponível em formato interativo (Swagger UI) e especificação OpenAPI 3.0.

### Acesso à Documentação

- **Swagger UI** (interface interativa para testar os endpoints diretamente no navegador):  
  http://localhost:8080/swagger-ui/index.html

- **Especificação OpenAPI (JSON)**:  
  http://localhost:8080/v3/api-docs

- **Especificação OpenAPI (YAML)**:  
  http://localhost:8080/v3/api-docs.yaml

### Recursos Disponíveis no Swagger UI

- Visualização completa de todos os endpoints
- Descrição detalhada de cada operação
- Schemas dos requests e responses (incluindo DTOs separados para request e response)
- Exemplos de requisições e respostas
- Possibilidade de executar chamadas diretamente na interface (Try it out)
- Autenticação (se necessário no futuro)

### Benefícios

- Documentação sempre atualizada com o código
- Facilita o consumo da API por outros desenvolvedores ou front-end
- Ajuda na validação de contratos da API durante o desenvolvimento

## Padrões e Boas Práticas

O projeto foi desenvolvido seguindo padrões consolidados da indústria e boas práticas de arquitetura, garantindo código limpo, manutenível e escalável.

### Arquitetura e Design Patterns

- **Arquitetura em Camadas**  
  Separação clara entre controller, service, domain (entidades e DTOs), infrastructure e exceptions.

- **DAO (Data Access Object)**  
  Implementação genérica com `GenericDAO` e factory para criação de DAOs específicos.

- **Factory Pattern**  
  `GenericDAOFactory` responsável por fornecer a implementação correta do DAO (JPA).

- **DTO Separado para Request e Response**  
  `ProductRequestDTO` (entrada) e `ProductResponseDTO` (saída) para controle total do contrato da API.

- **Mapper com MapStruct**  
  Mapeamento automático entre entidade e DTOs, com suporte a update parcial (ignore nulls).

- **Service com Interface**  
  `ProductService` + `ProductServiceImpl` para facilitar testes e futura troca de implementação.

### Boas Práticas Implementadas

- **Soft Delete**  
  Produtos desativados não são removidos fisicamente — campo `active` + filtro em todas as consultas.

- **Update Parcial**  
  Apenas os campos enviados no PATCH são atualizados, graças ao MapStruct com `NullValuePropertyMappingStrategy.IGNORE`.

- **Validação de Entrada**  
  Bean Validation (`@Valid`, `@NotBlank`, `@Positive`, etc) no controller.

- **Tratamento Global de Exceções**  
  `@ControllerAdvice` com `ErrorResponse` padronizado para respostas de erro consistentes.

- **Transações**  
  `@Transactional` na camada de service para garantir consistência nas operações no banco.

- **Documentação Automática**  
  SpringDoc OpenAPI + anotações Swagger para documentação sempre atualizada.

- **Testes em Duas Camadas**  
  Unitários (lógica de negócio) e de integração (API completa com banco em memória).

- **Migrações Versionadas**  
  Flyway para evolução segura do schema do banco.

Essas práticas tornam o código robusto, seguro e pronto para evolução futura em produção.
