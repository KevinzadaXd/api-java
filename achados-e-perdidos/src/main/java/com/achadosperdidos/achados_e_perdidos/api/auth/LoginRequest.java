package com.achadosperdidos.achados_e_perdidos.api.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciais de login")
public record LoginRequest(
        @Schema(description = "Email do usuário", example = "user@example.com")
        String email,
        @Schema(description = "Senha do usuário", example = "password123")
        String senha
) {}

