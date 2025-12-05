package com.achadosperdidos.achados_e_perdidos.infrastructure;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.achadosperdidos.achados_e_perdidos.domain.Item;
import com.achadosperdidos.achados_e_perdidos.domain.StatusRegistro;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    
    // Método para suportar a regra RB04
    long countByUsuario_IdAndStatus(Long idUsuario, StatusRegistro status);

    /**
     * Busca paginada de todos os itens.
     * Retorna Page para suportar paginação, filtros e ordenação.
     */
    Page<Item> findAll(Pageable pageable);

    /**
     * Busca paginada por status.
     */
    Page<Item> findByStatus(StatusRegistro status, Pageable pageable);

    /**
     * Busca paginada por categoria.
     */
    Page<Item> findByCategoria_Id(Long categoriaId, Pageable pageable);

    /**
     * Busca paginada por local.
     */
    Page<Item> findByLocal_Id(Long localId, Pageable pageable);

    /**
     * Busca paginada por usuário.
     */
    Page<Item> findByUsuario_Id(Long usuarioId, Pageable pageable);

    /**
     * Busca por texto livre em título e descrição com paginação.
     */
    @Query("SELECT i FROM Item i WHERE " +
           "LOWER(i.titulo) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(i.descricao) LIKE LOWER(CONCAT('%', :termo, '%'))")
    Page<Item> searchByTituloOrDescricao(@Param("termo") String termo, Pageable pageable);

    /**
     * Requisito: RF04.2 - Busca por palavra-chave e RF04.3 - Filtros.
     * Query nativa usando Full-Text Search (to_tsvector/to_tsquery) do PostgreSQL para desempenho (RNF03).
     * Usa JOIN para buscar por nome de categoria e local.
     * @param termo A palavra-chave fornecida pelo usuário.
     * @param categoriaNome Filtro opcional de nome de categoria.
     * @param localNome Filtro opcional de nome de local.
     * @param dataApos Filtro opcional para data mínima.
     * @return Lista de itens encontrados com filtros aplicados.
     */
    @Query(value = "SELECT i.* FROM item i " +
            "LEFT JOIN categoria c ON i.id_categoria = c.id " +
            "LEFT JOIN local_item l ON i.id_local = l.id " +
            "WHERE (to_tsvector('portuguese', i.titulo || ' ' || i.descricao) @@ to_tsquery('portuguese', :termo)) " +
            "AND (:categoriaNome IS NULL OR c.nome = :categoriaNome) " +
            "AND (:localNome IS NULL OR l.nome = :localNome) " +
            "AND (:dataApos IS NULL OR i.data_ocorrencia >= :dataApos) " +
            "ORDER BY i.data_ocorrencia DESC", nativeQuery = true)
    List<Item> searchByFullTextAndFilters(
            @Param("termo") String termo,
            @Param("categoriaNome") String categoriaNome,
            @Param("localNome") String localNome,
            @Param("dataApos") LocalDate dataApos
    );

    /**
     * Requisito: RF04.1 - Feed principal com os últimos ENCONTRADOS.
     */
    List<Item> findByStatusOrderByDataOcorrenciaDesc(StatusRegistro status);

    /**
     * Conta itens que usam uma categoria específica (para validação de integridade referencial).
     */
    long countByCategoria_Id(Long categoriaId);

    /**
     * Conta itens que usam um local específico (para validação de integridade referencial).
     */
    long countByLocal_Id(Long localId);

        // Legacy method names removed — use property path `usuario.id` (findByUsuario_Id / countByUsuario_IdAndStatus)

}