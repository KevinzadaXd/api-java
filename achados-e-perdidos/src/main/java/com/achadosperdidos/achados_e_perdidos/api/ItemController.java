package com.achadosperdidos.achados_e_perdidos.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.achadosperdidos.achados_e_perdidos.application.ItemService;
import com.achadosperdidos.achados_e_perdidos.domain.Item;
import com.achadosperdidos.achados_e_perdidos.domain.StatusRegistro;
import com.achadosperdidos.achados_e_perdidos.domain.Usuario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/itens")
@Tag(name = "Items", description = "Gerenciamento de itens perdidos e encontrados")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // --- MÉTODOS DE BUSCA (Públicos) ---

    /**
     * Endpoint para o Feed Principal (RF04.1). PÚBLICO.
     */
    @GetMapping("/feed")
    @Operation(summary = "Obter feed principal", description = "Retorna os itens mais recentes para exibição no feed")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feed obtido com sucesso")
    })
    public ResponseEntity<List<Item>> getFeedPrincipal() {
        List<Item> itens = itemService.getFeedPrincipal();
        return ResponseEntity.ok(itens);
    }

    /**
     * Endpoint de Busca e Filtragem (RF04.2, RF04.3). PÚBLICO.
     */
    @GetMapping("/search")
    @Operation(summary = "Buscar itens", description = "Busca itens por termo, categoria, local ou data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Itens encontrados com sucesso")
    })
    public ResponseEntity<List<Item>> buscarItens(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String local,
            @RequestParam(required = false) LocalDate dataApos
    ) {
        if (termo == null && categoria == null && local == null && dataApos == null) {
            return getFeedPrincipal();
        }
        
        List<Item> resultados = itemService.buscarItens(termo, categoria, local, dataApos);
        return ResponseEntity.ok(resultados);
    }

    /**
     * Lista todos os itens com paginação, filtragem e busca.
     * * Query Parameters:
     * - page: Número da página (0-indexed, padrão: 0)
     * - size: Quantidade de itens por página (padrão: 20)
     * - sort: Campo para ordenação (ex: dataOcorrencia,desc)
     * - categoria: Filtrar por ID da categoria
     * - local: Filtrar por ID do local
     * - status: Filtrar por status (PERDIDO ou ENCONTRADO)
     * - search: Busca por texto em título e descrição
     * * Exemplos:
     * GET /api/v1/itens?page=0&size=10
     * GET /api/v1/itens?page=0&size=20&categoria=1
     * GET /api/v1/itens?search=notebook&size=15
     */
    @GetMapping
    @Operation(summary = "Listar itens", description = "Lista todos os itens com suporte a paginação, filtragem por categoria/local/status e busca de texto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Itens listados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Status inválido fornecido")
    })
    public ResponseEntity<Page<Item>> listarItensComPaginacao(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "dataOcorrencia,desc") String sort,
            @RequestParam(required = false) Long categoria,
            @RequestParam(required = false) Long local,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        // Configurar paginação e ordenação
        String[] sortParams = sort.split(",");
        Sort.Order order = sortParams.length > 1 && "asc".equalsIgnoreCase(sortParams[1])
                ? Sort.Order.asc(sortParams[0])
                : Sort.Order.desc(sortParams[0]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));

        Page<Item> resultado;

        // Aplicar filtros
        if (search != null && !search.isEmpty()) {
            // Busca por texto livre
            resultado = itemService.buscarPorTextoComPaginacao(search, pageable);
        } else if (categoria != null) {
            // Filtro por categoria
            resultado = itemService.buscarPorCategoriaComPaginacao(categoria, pageable);
        } else if (local != null) {
            // Filtro por local
            resultado = itemService.buscarPorLocalComPaginacao(local, pageable);
        } else if (status != null && !status.isEmpty()) {
            // Filtro por status
            try {
                var statusEnum = StatusRegistro.valueOf(status.toUpperCase());
                resultado = itemService.buscarPorStatusComPaginacao(statusEnum, pageable);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Status inválido. Use: PERDIDO ou ENCONTRADO");
            }
        } else {
            // Sem filtros, retorna todos
            resultado = itemService.listarComPaginacao(pageable);
        }

        return ResponseEntity.ok(resultado);
    }

    // --- MÉTODOS CRUD PROTEGIDOS (Requer JWT) ---

    /**
     * Endpoint para registrar um item perdido ou encontrado (RF02.1). PROTEGIDO (JWT).
     * Requer que o usuário esteja autenticado (qualquer perfil: USUARIO ou ADMIN).
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Retorna 201 Created
    @PreAuthorize("hasAuthority('USUARIO') or hasAuthority('ADMIN')")
    @Operation(summary = "Criar novo item", description = "Registra um novo item perdido ou encontrado")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou limite de itens atingido"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Não autorizado")
    })
    public ResponseEntity<Item> registrarItem(
            @Valid @RequestBody ItemRequest request,
            Authentication authentication // Informações do usuário logado (via JWT Filter)
    ) {
        // Extrai o ID do usuário do contexto de segurança
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();
        Long idUsuario = usuarioLogado.getId();

        // Passa o DTO e o ID do usuário para a camada de serviço
        Item novoItem = itemService.registrarNovoItem(request, idUsuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(novoItem);
    }

    /**
     * Retorna um item por ID (Read Específico). PROTEGIDO.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obter item por ID", description = "Retorna os detalhes de um item específico")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Item não encontrado")
    })
    public ResponseEntity<Item> buscarItemPorId(@PathVariable Long id) {
        // NOTA: Esta rota é protegida por `anyRequest().authenticated()` no SecurityConfiguration.
        Optional<Item> item = itemService.buscarPorId(id);
        return item.map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Atualiza um item por ID (Update). PROTEGIDO.
     * Somente o criador ou ADMIN pode alterar.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USUARIO') or hasAuthority('ADMIN')")
    @Operation(summary = "Atualizar item", description = "Atualiza os dados de um item. Apenas o criador ou admin pode atualizar")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Você não pode atualizar este item"),
            @ApiResponse(responseCode = "404", description = "Item não encontrado")
    })
    public ResponseEntity<Item> atualizarItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            Authentication authentication
    ) {
        // Extrai o ID do usuário logado e o PERFIL
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();
        Long idUsuario = usuarioLogado.getId();
        String perfil = usuarioLogado.getPerfil().name(); // <-- Adicionado: Extrai o nome do perfil
        
        try {
            // Chama a lógica de serviço que verifica a posse, passando o perfil
            Item itemAtualizado = itemService.atualizarItem(id, request, idUsuario, perfil); // <-- Alterado: Passa o perfil
            return ResponseEntity.ok(itemAtualizado);
        } catch (IllegalArgumentException e) {
            // Item não encontrado
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            // Usuário não é o dono (403 Forbidden)
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); 
        }
    }

    /**
     * Deleta um item por ID (Delete). PROTEGIDO.
     * Somente o criador ou ADMIN pode deletar.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Retorna 204 No Content
    @PreAuthorize("hasAuthority('USUARIO') or hasAuthority('ADMIN')")
    @Operation(summary = "Deletar item", description = "Deleta um item. Apenas o criador ou admin pode deletar")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item deletado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Você não pode deletar este item"),
            @ApiResponse(responseCode = "404", description = "Item não encontrado")
    })
    public ResponseEntity<Void> deletarItem(
            @PathVariable Long id,
            Authentication authentication
    ) {
        // Extrai o ID do usuário logado e o PERFIL
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();
        Long idUsuario = usuarioLogado.getId();
        String perfil = usuarioLogado.getPerfil().name(); // <-- Adicionado: Extrai o nome do perfil
        
        try {
            // Chama a lógica de serviço que verifica a posse, passando o perfil
            itemService.deletarItem(id, idUsuario, perfil); // <-- Alterado: Passa o perfil
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            // Item não encontrado
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            // Usuário não é o dono (403 Forbidden)
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); 
        }
    }
}