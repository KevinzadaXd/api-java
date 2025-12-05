package com.achados_e_perdidos.config;

// Importação necessária para a anotação
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.achadosperdidos.achados_e_perdidos.domain.Perfil;
import com.achadosperdidos.achados_e_perdidos.domain.Usuario;
import com.achadosperdidos.achados_e_perdidos.infrastructure.UsuarioRepository;

import jakarta.transaction.Transactional;

@Configuration
public class DataLoader {

    // Adicione @Transactional ao método que retorna o CommandLineRunner
    @Bean
    @Transactional // <--- ADICIONE AQUI
    public CommandLineRunner initDatabase(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        
        return args -> {
            // Cria um usuário Admin se ele não existir
            if (repository.findByEmail("admin@admin.br").isEmpty()) {
                
                System.out.println("Criando usuário administrador inicial...");
                
                Usuario admin = new Usuario();
                admin.setEmail("admin@admin.br");
                admin.setSenha(passwordEncoder.encode("admin1234"));
                admin.setPerfil(Perfil.ADMIN);
                
                // O save() agora está garantido dentro de uma transação
                repository.save(admin);
                System.out.println("Usuário Admin criado com sucesso. Senha: admin123");
            }
        };
    }
}