package com.achadosperdidos.achados_e_perdidos.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.achadosperdidos.achados_e_perdidos.application.LocalService;
import com.achadosperdidos.achados_e_perdidos.domain.Local;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/locais")
@Tag(name = "Locations", description = "Gerenciamento de locais de ocorrência")
public class LocalController {

    private final LocalService localService;

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    // Endpoint público para listagem
    @GetMapping
    @Operation(summary = "Listar locais", description = "Lista todos os locais disponíveis (acesso público)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Locais listados com sucesso")
    })
    public ResponseEntity<List<Local>> listarLocais() {
        return ResponseEntity.ok(localService.listarTodos());
    }

    // --- REQUIERE PERMISSÃO ADMIN (RF02.3) ---

    // Permite apenas usuários com o perfil 'ADMIN' para criar, atualizar e deletar
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')") // Proteção por Perfil
    @Operation(summary = "Criar local", description = "Cria um novo local de ocorrência (apenas admin)")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Local criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado - apenas admin")
    })
    public ResponseEntity<Local> criarLocal(@RequestBody Local local) {
        Local novoLocal = localService.criarLocal(local);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoLocal);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')") // Proteção por Perfil
    @Operation(summary = "Atualizar local", description = "Atualiza um local existente (apenas admin)")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Local atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado - apenas admin"),
            @ApiResponse(responseCode = "404", description = "Local não encontrado")
    })
    public ResponseEntity<Local> atualizarLocal(@PathVariable Long id, @RequestBody Local local) {
        Local localAtualizado = localService.atualizarLocal(id, local);
        return ResponseEntity.ok(localAtualizado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')") // Proteção por Perfil
    @Operation(summary = "Deletar local", description = "Deleta um local (apenas admin)")
    @SecurityRequirement(name = "Bearer JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Local deletado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado - apenas admin"),
            @ApiResponse(responseCode = "404", description = "Local não encontrado")
    })
    public ResponseEntity<Void> deletarLocal(@PathVariable Long id) {
        localService.deletarLocal(id);
        return ResponseEntity.noContent().build();
    }
}