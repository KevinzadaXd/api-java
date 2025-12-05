package com.achadosperdidos.achados_e_perdidos.infrastructure;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.achadosperdidos.achados_e_perdidos.domain.Local;

@Repository
public interface LocalRepository extends JpaRepository<Local, Long> {

    // Método para evitar locais duplicados
    Optional<Local> findByNomeIgnoreCase(String nome);
}