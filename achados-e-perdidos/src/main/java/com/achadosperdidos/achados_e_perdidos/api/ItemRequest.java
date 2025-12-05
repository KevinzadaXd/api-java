package com.achadosperdidos.achados_e_perdidos.api;

import java.time.LocalDate;

import com.achadosperdidos.achados_e_perdidos.domain.StatusRegistro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
// Importação alterada: removemos lombok.Value
import lombok.Data; // <-- Importamos @Data
import lombok.AllArgsConstructor; // <-- Importamos @AllArgsConstructor

/**
 * DTO para receber os dados de registro de um novo item (RF02.1).
 * Usa @Data do Lombok para gerar getters e setters (padrão JavaBean),
 * corrigindo os erros de compilação no ItemService.
 * * Validações implementadas:
 * - Título: obrigatório, mínimo 3 caracteres, máximo 255 caracteres
 * - Descrição: obrigatória, mínimo 5 caracteres, máximo 2000 caracteres
 * - Status: obrigatório (PERDIDO ou ENCONTRADO)
 * - Categoria e Local: IDs obrigatórios (validados contra banco)
 * - Data: obrigatória, não pode ser futura
 * - Foto: opcional
 */
@Data // <-- Usamos @Data (que gera os getTitulo(), getDescricao(), etc.)
@AllArgsConstructor // <-- Adicionamos @AllArgsConstructor para manter o construtor
@Schema(description = "DTO para registro de um novo item perdido ou encontrado. Todos os campos exceto urlFoto são obrigatórios.")
public class ItemRequest {

    @NotBlank(message = "O título é obrigatório")
    @Size(min = 3, max = 255, message = "O título deve ter entre 3 e 255 caracteres")
    String titulo;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(min = 5, max = 2000, message = "A descrição deve ter entre 5 e 2000 caracteres")
    String descricao;

    @NotNull(message = "O status inicial (PERDIDO/ENCONTRADO) é obrigatório")
    StatusRegistro status;

    @NotNull(message = "O ID da categoria é obrigatório")
    Long idCategoria;

    @NotNull(message = "O ID do local é obrigatório")
    Long idLocal;

    @NotNull(message = "A data da ocorrência é obrigatória")
    @PastOrPresent(message = "A data não pode ser no futuro")
    LocalDate dataOcorrencia;

    String urlFoto;
    
    // NOTA: Se o problema de ambiente do Lombok persistir, você pode
    // adicionar os getters manualmente aqui, assim como fizemos
    // em Usuario.java e Item.java:
    /*
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    // ... e assim por diante para todos os campos
    */
}