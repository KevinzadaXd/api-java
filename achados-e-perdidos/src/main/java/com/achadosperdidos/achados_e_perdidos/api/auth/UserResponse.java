package com.achadosperdidos.achados_e_perdidos.api.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados públicos do usuário")
public record UserResponse(
        @Schema(description = "ID do usuário", example = "1")
        Long id,
        @Schema(description = "Email do usuário", example = "user@example.com")
        String email,
        @Schema(description = "Perfil do usuário", example = "USUARIO")
        String perfil
) {}

