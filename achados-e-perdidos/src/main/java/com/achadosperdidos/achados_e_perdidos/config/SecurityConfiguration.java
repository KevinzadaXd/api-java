package com.achadosperdidos.achados_e_perdidos.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.achadosperdidos.achados_e_perdidos.infrastructure.security.JwtAuthenticationFilter;
import com.achadosperdidos.achados_e_perdidos.infrastructure.security.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Habilita @PreAuthorize e @PostAuthorize
public class SecurityConfiguration {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter; 

    public SecurityConfiguration(UserDetailsServiceImpl userDetailsService, JwtAuthenticationFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService; 
        this.jwtAuthFilter = jwtAuthFilter;
    }

    /**
     * Bean para configurar o CORS (Cross-Origin Resource Sharing).
     * Permite que o frontend (ex: http://localhost:5177) acesse a API.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Define as origens permitidas (seu frontend)
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5177"));
        // Define os métodos HTTP permitidos
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Define os cabeçalhos permitidos
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        // Permite o envio de credenciais (cookies, etc.)
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Aplica a configuração a todas as rotas da API
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Define o codificador de senha (Hasher) para ser usado na autenticação (RNF02).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Configura o provedor de autenticação customizado.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder()); 
        return authProvider;
    }
    
    /**
     * Expõe o AuthenticationManager, essencial para o AuthController (Login).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
    
    /**
     * Define a cadeia de filtros de segurança (SecurityFilterChain) (RNF02).
     * 
     * Regras de acesso:
     * 1. Públicos (sem token): /login, /register, GET /categorias, GET /locais, GET /itens, /search, /feed
     * 2. Autenticados: GET /itens/{id}, POST/PUT/DELETE /itens/{id} (com validação de posse)
     * 3. ADMIN only: POST/PUT/DELETE /categorias, POST/PUT/DELETE /locais
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Aplica a configuração CORS definida no bean 'corsConfigurationSource'
            .cors(Customizer.withDefaults())
            
            // 1. Desabilita CSRF (stateless API)
            .csrf(AbstractHttpConfigurer::disable)
            
            // 2. Define a política de sessão como STATELESS (JWT)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 3. Define as regras de autorização para os endpoints
            .authorizeHttpRequests(authorize -> authorize
                // ========== ROTAS PÚBLICAS (permitAll) ==========
                .requestMatchers("/api/v1/auth/login", "/api/v1/auth/register").permitAll()
                
                // GET públicos (leitura de dados sem autenticação)
                .requestMatchers(HttpMethod.GET, "/api/v1/categorias").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/locais").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/itens").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/itens/feed").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/itens/search").permitAll()
                
                // ========== CATEGORIAS - Apenas ADMIN pode criar/atualizar/deletar ==========
                .requestMatchers(HttpMethod.POST, "/api/v1/categorias").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/categorias/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/categorias/**").hasAuthority("ADMIN")
                
                // ========== LOCAIS - Apenas ADMIN pode criar/atualizar/deletar ==========
                .requestMatchers(HttpMethod.POST, "/api/v1/locais").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/locais/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/locais/**").hasAuthority("ADMIN")
                
                // ========== ITENS - Usuários autenticados (USUARIO ou ADMIN) ==========
                // GET um item específico requer autenticação
                .requestMatchers(HttpMethod.GET, "/api/v1/itens/{id}").authenticated()
                // POST/PUT/DELETE requerem autenticação (validação de posse fica no Controller/Service)
                .requestMatchers(HttpMethod.POST, "/api/v1/itens").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/itens/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/v1/itens/**").authenticated()
                
                // ========== QUALQUER OUTRA ROTA ==========
                .anyRequest().authenticated()
            );

        // 4. Adiciona o provedor de autenticação customizado
        http.authenticationProvider(authenticationProvider());
        
        // 5. Injeta o filtro JWT ANTES do filtro de Login/Senha padrão (RNF02)
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); 
        
        return http.build();
    }
}