// src/main/java/com/achadosperdidos/achados_e_perdidos/infrastructure/UsuarioRepository.java
package com.achadosperdidos.achados_e_perdidos.infrastructure;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.achadosperdidos.achados_e_perdidos.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    // Método para buscar o usuário pelo e-mail (RF01.1)
    Optional<Usuario> findByEmail(String email);
}