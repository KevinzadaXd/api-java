# 📌 Achados e Perdidos (Lost and Found) - API REST

Uma API REST, desenvolvida em **Java** com **Spring Boot**, dedicada a gerenciar o ciclo de vida de itens perdidos e encontrados. O projeto implementa autenticação segura via **JWT** e controle de acesso granular por perfis (USUARIO e ADMIN).

---

## 1. 🚀 Visão Geral e Stack Tecnológica

O projeto é a espinha dorsal de um sistema de Achados e Perdidos, fornecendo todos os endpoints necessários para um frontend moderno.

| Característica | Detalhe |
| :--- | :--- |
| **Framework Base** | **Spring Boot 3.2.0**. |
| **Linguagem / Versão** | Java 21. |
| **Persistência** | **Spring Data JPA** e **PostgreSQL**. |
| **Segurança** | **Spring Security** com **JSON Web Tokens (JWT)** (Stateless). |
| **Documentação** | Springdoc OpenAPI (Swagger UI). |

---

## 2. 🏛️ Arquitetura e Padrões de Código

A aplicação adota uma **Arquitetura em Camadas (Layered Architecture)**, garantindo a clara separação de responsabilidades e facilitando a manutenção e a escalabilidade.

| Camada | Pacote | Responsabilidade |
| :--- | :--- | :--- |
| **Apresentação** | `api` | Controllers: Lida com requisições HTTP, serialização/desserialização e retorna respostas. |
| **Regra de Negócio** | `application` | Services: Contém a lógica de negócio principal, validações e orquestração de dados (ex: Regra de limite de itens perdidos). |
| **Domínio** | `domain` | Entidades JPA (`@Entity`) e Enums: Modelo de dados principal (`Item`, `Usuario`, `Perfil`). |
| **Infraestrutura**| `infrastructure`| Repositórios (Spring Data JPA) e Componentes de Segurança (JWT Filter/Service). |

### Entidades de Domínio
* **`Item`**: Representa o objeto perdido ou encontrado, com status, categoria, local e **`idUsuarioRegistro`** para rastrear o criador.
* **`Usuario`**: Estende `UserDetails`, integrando-se nativamente ao Spring Security. Possui os perfis **USUARIO** e **ADMIN**.

***

## 3. 🔒 Segurança e Autorização (JWT)

A segurança é implementada através de um sistema de autenticação *stateless* baseado em JWT, com políticas de autorização de posse rigorosas.

### Componentes de Segurança
* **JWT:** Gerado pelo `JwtService` e validado pelo `JwtAuthenticationFilter`.
* **Policy:** `SessionCreationPolicy.STATELESS` (sem sessões de servidor).
* **Criptografia:** Senhas são armazenadas usando o algoritmo forte **`BCryptPasswordEncoder`**.

### Regras de Autorização Granular
A autorização para modificar itens (`PUT`, `DELETE`) é controlada na camada `Application (Service)`, seguindo o princípio da menor privilégio:

| Regra de Acesso | Endpoint | Perfil | Condição |
| :--- | :--- | :--- | :--- |
| **Acesso Público** | `GET /itens/search`, `/categorias` | Público | Não requer token. |
| **Acesso Protegido**| `GET /itens/{id}` | Autenticado | Requer qualquer JWT válido. |
| **Posse de Item** | `PUT /itens/{id}`, `DELETE /itens/{id}` | USUARIO | **Somente o usuário criador do item (owner) pode modificar/deletar.** |
| **Bypass de Posse** | `PUT /itens/{id}`, `DELETE /itens/{id}` | ADMIN | **ADMIN** pode modificar ou deletar **qualquer item**, ignorando a regra de posse. |
| **Administrativo** | `POST /categorias`, `/locais` | ADMIN | Restrito apenas a administradores. |

***

## 4. 🔗 Endpoints Principais

A API utiliza o prefixo `/api/v1` em todas as rotas.

| Funcionalidade | Endpoint | Método | Detalhe |
| :--- | :--- | :--- | :--- |
| **Login** | `/auth/login` | `POST` | Retorna o JWT. |
| **Registro** | `/auth/register` | `POST` | Cria usuário com perfil `USUARIO`. |
| **Feed Principal** | `/itens/feed` | `GET` | Itens recentes (público). |
| **Busca Detalhada** | `/itens/search` | `GET` | Busca por texto, categoria, local e data (público). |
| **CRUD de Item** | `/itens` | `POST/PUT/DELETE` | Criação, atualização e exclusão de itens (Protegido/Posse). |
| **CRUD de Categorias** | `/categorias` | `POST/PUT/DELETE` | Gerenciamento restrito a ADMIN. |

***

## 5. 🛠️ Como Executar o Projeto Localmente

### Pré-requisitos
1.  **Java JDK 21**.
2.  **PostgreSQL** rodando, com um banco de dados criado (verificar `application.properties`).
3.  **Maven** (o wrapper `mvnw` é recomendado).

### Configuração
Edite o arquivo `src/main/resources/application.properties` com suas credenciais do banco de dados e a chave secreta JWT.

```properties
# Exemplo em application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/achadosperdidos_db
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
jwt.secret-key=SUA_CHAVE_SECRETA_DEVE_SER_MUITO_LONGA # Chave secreta para JWT
