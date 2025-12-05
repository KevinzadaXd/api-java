// src/main/java/com/achadosperdidos/domain/StatusRegistro.java
package com.achadosperdidos.achados_e_perdidos.domain;

public enum StatusRegistro {
    PERDIDO,    // O usuário define o status inicial como "PERDIDO" [cite: 42]
    ENCONTRADO, // O usuário define o status inicial como "ENCONTRADO" [cite: 42]
    DEVOLVIDO,  // Status alterado após a recuperação [cite: 43]
    ARQUIVADO   // Registros são arquivados após 90 dias [cite: 44, 89]
}