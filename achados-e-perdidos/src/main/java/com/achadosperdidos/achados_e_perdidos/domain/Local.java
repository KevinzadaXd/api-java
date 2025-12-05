package com.achadosperdidos.achados_e_perdidos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidade de domínio para armazenar locais (ex: Bloco A, Biblioteca, Cantina).
 * Requisito: RF02.3 - CRUD de Locais (Admin).
 */
@Entity
@Table(name = "local_item") // 'local' pode ser uma palavra reservada do SQL
@Data
@NoArgsConstructor
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do local é obrigatório")
    @Size(min = 3, max = 150, message = "O nome deve ter entre 3 e 150 caracteres")
    @Column(nullable = false, unique = true)
    private String nome;
}