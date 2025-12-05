package com.achadosperdidos.achados_e_perdidos.infrastructure.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Ignora o filtro para endpoints públicos de autenticação
            if (request.getServletPath().startsWith("/api/v1/auth/")) {
                filterChain.doFilter(request, response);
                return;
            }

            final String authHeader = request.getHeader("Authorization");
            final String jwt;
            final String userEmail;

            // 1. Verifica se o cabeçalho Authorization existe e começa com "Bearer "
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                logger.debug("Authorization header missing or invalid for path: {}", request.getServletPath());
                filterChain.doFilter(request, response);
                return;
            }

            // 2. Extrai o token (remove "Bearer ")
            jwt = authHeader.substring(7);
            
            // 3. Extrai o e-mail do token
            userEmail = jwtService.extractUsername(jwt); 

            // 4. Se o e-mail foi encontrado E o usuário ainda não está autenticado
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Carrega os detalhes do usuário do DB
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                // 5. Valida o token (assinatura e expiração)
                if (jwtService.isTokenValid(jwt, userDetails)) { 
                    // Cria o objeto de autenticação
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    // 6. Define a autenticação no contexto de segurança
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("JWT Token validado para usuário: {}", userEmail);
                } else {
                    logger.warn("JWT Token inválido ou expirado para usuário: {}", userEmail);
                }
            } else if (userEmail == null) {
                logger.warn("Não foi possível extrair username do JWT token");
            }
            // Passa para o próximo filtro na cadeia
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            logger.error("Erro ao processar JWT Token: {}", e.getMessage(), e);
            filterChain.doFilter(request, response);
        }
    }
}