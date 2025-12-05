package com.achadosperdidos.achados_e_perdidos.infrastructure;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.achadosperdidos.achados_e_perdidos.domain.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Método para evitar categorias duplicadas
    Optional<Categoria> findByNomeIgnoreCase(String nome);
}