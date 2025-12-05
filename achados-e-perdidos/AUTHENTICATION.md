# Autenticação JWT - Documentação

## Overview
O sistema implementa autenticação baseada em JWT (JSON Web Tokens) com Spring Security 7.0 e JJWT 0.12.5.

## Fluxo de Autenticação

### 1. Login (Endpoint Público)
```
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@admin.br",
  "senha": "admin1234"
}

Response (HTTP 201):
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBhZG1pbi5iciIsImlhdCI6MTc2NDc5NjE2MSwiZXhwIjoxNzY0ODgyNTYxfQ...."
}
```

### 2. Acessar Endpoint Protegido
```
POST /api/v1/itens
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "titulo": "Carteira Vermelha",
  "descricao": "Carteira vermelha com documentos",
  "categoria": "Acessórios",
  "local": "Rua XV de Novembro",
  "status": "PERDIDO",
  "dataOcorrencia": "2025-12-01"
}

Response (HTTP 201):
{
  "id": 1,
  "titulo": "Carteira Vermelha",
  "idUsuarioRegistro": 1,
  ...
}
```

## Configuração

### JWT Secret Key
- **Local**: `src/main/resources/application.properties`
- **Propriedade**: `jwt.secret-key`
- **Valor**: Base64 encoded string (min 32 bytes)
- **Expiração**: `jwt.expiration-time=86400000` (24 horas)

### Security Configuration
- **CSRF**: Desativado (API stateless)
- **Sessões**: STATELESS (não usa sessions, apenas JWT)
- **PasswordEncoder**: BCryptPasswordEncoder
- **Algorithm**: HMAC-SHA256 (HS256)

## Endpoints

### Públicos (sem JWT)
- `POST /api/v1/auth/login` - Login
- `POST /api/v1/auth/register` - Registro (se implementado)
- `GET /api/v1/categorias` - Listar categorias

### Protegidos (requer JWT válido)
- `POST /api/v1/itens` - Registrar item perdido/encontrado
- `GET /api/v1/itens/{id}` - Obter detalhes do item
- `PUT /api/v1/itens/{id}` - Atualizar item
- `DELETE /api/v1/itens/{id}` - Deletar item

## Componentes

### 1. SecurityConfiguration
Configura o Spring Security:
- Desativa CSRF
- Define política de sessão STATELESS
- Adiciona JwtAuthenticationFilter
- Define regras de autorização por endpoint

### 2. JwtAuthenticationFilter
Filtro que intercepta requests:
- Ignora `/api/v1/auth/**` (endpoints públicos)
- Extrai JWT do header `Authorization: Bearer <token>`
- Valida assinatura e expiração do token
- Carrega usuário do banco de dados
- Define autenticação no SecurityContext

### 3. JwtService
Serviço de JWT:
- `generateToken()` - Cria JWT com o username como subject
- `extractUsername()` - Extrai email do token
- `isTokenValid()` - Valida assinatura e expiração
- Usa JJWT library com HS256

### 4. AuthController
Endpoint de autenticação:
- Recebe email e senha
- Usa AuthenticationManager para validar credentials
- Gera JWT no sucesso
- Retorna token para cliente

## Segurança

### Password Hashing
Senhas são armazenadas com BCrypt:
```
Senha: "admin1234"
Hash: "$2a$10$..." (gerado aleatoriamente, salvo no BD)
```

### Token Expiration
- **Padrão**: 24 horas (86400000 ms)
- **Configurável**: Via `jwt.expiration-time` em properties

### Validação de Token
1. Verifica assinatura (HS256 com secret key)
2. Verifica expiração (claims: exp)
3. Verifica username (claims: sub)
4. Carrega usuário do BD e valida authorities

## Usuário Padrão

Sistema cria automaticamente na inicialização:
```
Email: admin@admin.br
Senha: admin1234
Perfil: ADMIN
```

## Troubleshooting

### 403 Forbidden em endpoint protegido
- Verifique se JWT está no header: `Authorization: Bearer <token>`
- Verifique se token não expirou
- Verifique se endpoint está configurado como `authenticated()`

### 401 Unauthorized
- JWT inválido ou ausente
- Secret key diferente da usada para gerar token
- Token expirado

### 400 Bad Request
- JSON inválido
- Campos obrigatórios ausentes
- Formato de JWT inválido (não segue padrão `Header.Payload.Signature`)

## Testes

```bash
# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@admin.br","senha":"admin1234"}'

# Acessar com token
TOKEN="eyJhbGciOiJIUzI1NiJ9..."
curl -X POST http://localhost:8080/api/v1/itens \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"...",...}'
```

## Melhorias Futuras

1. **Refresh Token**: Adicionar token de refresh para renovar JWT
2. **Logout**: Implementar lista de tokens revogados
3. **Rate Limiting**: Limitar tentativas de login
4. **Two-Factor Auth**: Autenticação de dois fatores
5. **OAuth2**: Integração com provedores externos (Google, GitHub, etc.)
