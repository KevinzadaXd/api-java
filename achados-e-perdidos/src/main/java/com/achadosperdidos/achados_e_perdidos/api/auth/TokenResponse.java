package com.achadosperdidos.achados_e_perdidos.api.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT retornado após autenticação bem-sucedida")
public record TokenResponse(
        @Schema(description = "JWT token para usar em requisições autenticadas", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String token
) {}

