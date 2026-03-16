# Envio Rápido API --- Sistema de Cadastro e Cálculo de Frete

API REST desenvolvida em Java Spring Boot, implementada como solução
para o desafio "Envio Rápido API".\
Atende a todos os requisitos básicos:

-   Cadastro e autenticação de usuários via JWT
-   Registro de solicitações de envio
-   Validação de CEP com ViaCEP
-   Cálculo de frete com API externa (MelhorEnvio)
-   Documentação com Swagger

A API segue boas práticas de desenvolvimento, validação, segurança e
padrão REST.

------------------------------------------------------------------------

# Índice

-   [1 - Sobre o Projeto](#-sobre-o-projeto)
-   [2 - Arquitetura](#-arquitetura)
-   [3 - Tecnologias Utilizadas](#-tecnologias-utilizadas)
-   [4 - Como Rodar o Projeto](#-como-rodar-o-projeto)
-   [5 - Variáveis de Ambiente](#-variáveis-de-ambiente)
-   [6 - Endpoints](#-endpoints)
-   [7 - Fluxo Interno do Cálculo de
    Frete](#-fluxo-interno-do-cálculo-de-frete)
-   [8 - Validações Implementadas](#-validações-implementadas)
-   [9 - Tratamento de Erros](#-tratamento-de-erros)
-   [10 - Melhorias Extras (Exceeds)](#-melhorias-extras-exceeds)

------------------------------------------------------------------------

# 1. Sobre o Projeto

O sistema Envio Rápido automatiza o processo de criação e cálculo de
envios.\
Ao receber uma solicitação, ele:

1.  Valida os dados obrigatórios
2.  Valida CEPs usando a API ViaCEP
3.  Consulta a API externa (MelhorEnvio) para obter preços e prazos
4.  Combina e retorna os dados do frete ao cliente
5.  Salva o envio no banco

Tudo protegido com autenticação JWT.

------------------------------------------------------------------------

# 2. Arquitetura

### Organização em Camadas

    src/
     ├── config/
        ├── security/
     ├── controllers/
        ├── exceptions/
     ├── DTOs/
     ├── exceptions/
     ├── models/
     ├── repositories/
     ├── services/

### Fluxo da Aplicação

``` mermaid
flowchart TD
    Client --> Controller
    Controller --> AuthService
    Controller --> UserService
    Controller --> EnvioService

    EnvioService --> ViaCEP[ViaCEP API]
    EnvioService --> MelhorEnvio[MelhorEnvio API]

    EnvioService --> Repository[MySQL Database]
```

------------------------------------------------------------------------

# 3. Tecnologias Utilizadas

-   Java 21
-   Spring Boot
-   Spring Web
-   Spring Security + JWT
-   Validation API
-   Spring Data JPA / Hibernate
-   MySQL
-   RestTemplate / HttpClient
-   JUnit

------------------------------------------------------------------------

# 5. Como Rodar o Projeto

### Pré-requisitos

-   Java 21
-   Maven
-   MySQL

------------------------------------------------------------------------

### Clonar o projeto

``` sh
git clone https://git.gft.com/gohv/desafio-api.git
```

------------------------------------------------------------------------

### Rodar o projeto

``` sh
mvn spring-boot:run
```

------------------------------------------------------------------------

# 6. Variáveis de Ambiente

Edite seu `application.properties`:

``` properties
spring.datasource.url=jdbc:mysql://localhost:{SUA_PORTA}/enviorapido?createDatabaseIfNotExist=true
spring.datasource.username={SEU_USUARIO}
spring.datasource.password=SUA_SENHA

# ViaCEP
viacep.url=https://viacep.com.br/ws/

# MelhorEnvio
melhorenvio.api.url=https://api.melhorenvio.com.br/
melhorenvio.api.token=SEU_TOKEN

# JWT
api.security.token.secret=SUA_CHAVE_SECRETA
api.security.token.expiration-ms=86400000
```

------------------------------------------------------------------------

# 7. Endpoints

------------------------------------------------------------------------

## Autenticação

### **POST /auth/login**

**Body**

``` json
{
  "email": "email@teste.com",
  "password": "senhaDe8A20Digitos"
}
```

**Retorno**

``` json
{
  "token": "jwt-token..."
}
```

------------------------------------------------------------------------

## Usuários

### **POST /users**

**Body**

``` json
{
  "name": "usuario",
  "email": "usuario@teste.com",
  "password": "senhaDe8A20Digitos",
  "endereco": "Rua teste, 123"
}
```

**Retorno**

*200 OK*

### **GET /users/{id}**

Retorna:

``` json
{
  "name": "Fulano",
  "email": "fulano@email.com"
}
```

------------------------------------------------------------------------

## Envios (Frete)

### **POST /api/envios**

**Body**

``` json
{
  "userId": 1,
  "cepOrigem": "01001000",
  "cepDestino": "20040000",
  "altura": 20,
  "largura": 25,
  "comprimento": 15
}
```

**Retorno**

``` json
{
  "nomeRemetente": "usuario",
  "endereco": "Rua teste 123",
  "cepOrigem": "01001000",
  "cepDestino": "20010010",
  "frete":
  {
    "valorPAC": 27.90,
    "prazoPAC": 8,
    "valorSedex": 39.20,
    "prazoSedex": 3
  },
  "mensagem": "Cálculo de frete realizado com sucesso"
}
```

------------------------------------------------------------------------

### **GET /api/envios/{id}**

**Retorno**

``` json
{
    "id": 1,
    "user": {
        "id": 1,
        "name": "usuario",
        "email": "usuario@teste.com",
        "endereco": "Rua teste 123",
        "enabled": true,
        "authorities": [
            {
                "authority": "ROLE_USER"
            }
        ],
        "username": "usuario@teste.com",
        "accountNonLocked": true,
        "credentialsNonExpired": true,
        "accountNonExpired": true
    },
    "cepOrigem": "01001000",
    "cepDestino": "20010010",
    "larguraCaixa": 30.0,
    "alturaCaixa": 10.0,
    "comprimentoCaixa": 20.0,
    "valorSedex": 27.90,
    "prazoPac": 8,
    "prazoSedex": 39.20,
    "valorPac": 3
}
```

------------------------------------------------------------------------

# 8. Fluxo Interno do Cálculo de Frete

1.  Validar campos obrigatórios
3.  Chamar ViaCEP
4.  Chamar MelhorEnvio
5.  Combinar valores e prazos
6.  Retornar resposta padronizada
7.  (Extra) Salvar envio no banco

------------------------------------------------------------------------

# 9. Validações Implementadas

-   Formato do CEP
-   CEP existente (ViaCEP → `"erro": true`)
-   Campos obrigatórios
-   Tipos numéricos
-   Email com anotação `@Email`
-   Senha válida
-   Usuário duplicado
-   Token JWT obrigatório
-   Validação antes de chamadas externas (CEP, produto etc.)

------------------------------------------------------------------------

# 10. Tratamento de Erros

A API possui handler global de exceções nomeado RestExceptionHandler dentro do pacote de exceptions dentro de controllers (`@RestControllerAdvice`).

  Erro | Status | Descrição
  ------------------------ -------- ------------------------------------
  Campo inválido | 400 | Falha de validação
  CEP inexistente | 404 | ViaCEP retornou erro
  Usuário não encontrado | 404 | ID inexistente
  Login inválido | 401 | Credenciais incorretas
  Token ausente/inválido | 403 | Acesso negado
  API externa falhou | 503 | ViaCEP ou MelhorEnvio indisponível

------------------------------------------------------------------------

# 11. Melhorias Extras (Exceeds)

Este projeto implementa:

- Persistência completa dos envios
- Endpoint GET /api/envios/{id}
- Status HTTP adicionais (204, 404, 409, 403,)
- Dois verbos HTTP extras (Head e Options), implementados pelo próprio Spring Boot
- Cobertura de 80% da lógica com testes unitários
