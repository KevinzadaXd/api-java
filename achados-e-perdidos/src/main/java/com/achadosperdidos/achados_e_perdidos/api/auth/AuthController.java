// src/main/java/com/achadosperdidos/achados_e_perdidos/api/auth/AuthController.java
package com.achadosperdidos.achados_e_perdidos.api.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.achadosperdidos.achados_e_perdidos.domain.Perfil;
import com.achadosperdidos.achados_e_perdidos.domain.Usuario;
import com.achadosperdidos.achados_e_perdidos.infrastructure.UsuarioRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Login e registro de usuários")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            AuthenticationManager authenticationManager, 
            JwtService jwtService,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Endpoint de Login - Autentica usuário e retorna JWT
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    @Operation(summary = "Fazer login", description = "Autentica um usuário e retorna um JWT token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login bem-sucedido, token retornado"),
            @ApiResponse(responseCode = "400", description = "Credenciais inválidas"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        
        // 1. Tenta autenticar o usuário
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );
        
        // 2. Se a autenticação for bem-sucedida, gera o token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwt = jwtService.generateToken(userDetails);
        
        // 3. Retorna o token
        return ResponseEntity.ok(new TokenResponse(jwt));
    }

    /**
     * Endpoint de Registro - Cria novo usuário com perfil USER por padrão
     * POST /api/v1/auth/register
     * Body: { "email": "user@example.com", "senha": "password123", "perfil": "USUARIO" }
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria uma nova conta de usuário com perfil USUARIO")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Email ou senha inválidos"),
            @ApiResponse(responseCode = "409", description = "Email já cadastrado"),
            @ApiResponse(responseCode = "403", description = "Não é permitido criar conta ADMIN")
    })
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        
        // Validar se email já existe
        if (usuarioRepository.findByEmail(request.email()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Email já cadastrado"));
        }
        
        // Validar email básico
        if (!request.email().contains("@")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Email inválido"));
        }
        
        // Validar senha
        if (request.senha() == null || request.senha().length() < 4) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Senha deve ter no mínimo 4 caracteres"));
        }
        
        // Validar perfil - apenas USUARIO e ADMIN permitidos
        Perfil perfil = Perfil.USUARIO; // Default
        if (request.perfil() != null && !request.perfil().isEmpty()) {
            try {
                perfil = Perfil.valueOf(request.perfil().toUpperCase());
                // Impedir que usuários criem contas ADMIN via register
                if (perfil == Perfil.ADMIN) {
                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(new ErrorResponse("Não é permitido criar conta ADMIN via registro. Contate um administrador."));
                }
            } catch (IllegalArgumentException e) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse("Perfil inválido. Valores aceitos: USUARIO"));
            }
        }
        
        // Criar novo usuário
        Usuario novoUsuario = new Usuario();
        novoUsuario.setEmail(request.email());
        novoUsuario.setSenha(passwordEncoder.encode(request.senha()));
        novoUsuario.setPerfil(perfil);
        
        Usuario usuarioSalvo = usuarioRepository.save(novoUsuario);
        
        // Retornar resposta com dados do usuário criado
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new UserResponse(usuarioSalvo.getId(), usuarioSalvo.getEmail(), usuarioSalvo.getPerfil().name()));
    }
}
