package com.achadosperdidos.achados_e_perdidos.api.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para registro de novo usuário")
public record RegisterRequest(
        @Schema(description = "Email do novo usuário", example = "newuser@example.com")
        String email,
        @Schema(description = "Senha do novo usuário", example = "securePass123")
        String senha,
        @Schema(description = "Perfil do usuário (apenas USUARIO permitido via registro)", example = "USUARIO")
        String perfil
) {}

