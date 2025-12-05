package com.achadosperdidos.achados_e_perdidos.api.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de erro simples")
public record ErrorResponse(
        @Schema(description = "Mensagem de erro", example = "Email já cadastrado")
        String message
) {}

