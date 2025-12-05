// src/main/java/com/achadosperdidos/domain/Item.java
package com.achadosperdidos.achados_e_perdidos.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "item")
@Data
@NoArgsConstructor // Construtor sem argumentos (Lombok)
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O título não pode ser vazio")
    @Column(nullable = false)
    private String titulo;

    @NotBlank(message = "A descrição não pode ser vazia")
    @Column(columnDefinition = "TEXT")
    private String descricao;

    @NotNull(message = "O status é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRegistro status;

    @NotNull(message = "A categoria é obrigatória")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @NotNull(message = "O local é obrigatório")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_local", nullable = false)
    private Local local;

    @NotNull(message = "A data da ocorrência é obrigatória")
    @PastOrPresent(message = "A data não pode ser no futuro")
    @Column(nullable = false)
    private LocalDate dataOcorrencia;

    private String urlFoto;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_registro", nullable = false)
    @NotNull(message = "O usuário de registro é obrigatório")
    private Usuario usuario;
    
    public Long getIdUsuarioRegistro() {
        return this.usuario != null ? this.usuario.getId() : null;
    }

    public void setIdUsuarioRegistro(Long idUsuario) {
        if (idUsuario == null) {
            this.usuario = null;
            return;
        }
        Usuario u = new Usuario();
        u.setId(idUsuario);
        this.usuario = u;
    }
}
