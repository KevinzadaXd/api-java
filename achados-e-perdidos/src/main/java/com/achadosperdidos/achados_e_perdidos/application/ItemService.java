package com.achadosperdidos.achados_e_perdidos.application;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.achadosperdidos.achados_e_perdidos.api.ItemRequest;
import com.achadosperdidos.achados_e_perdidos.domain.Item;
import com.achadosperdidos.achados_e_perdidos.domain.StatusRegistro;
import com.achadosperdidos.achados_e_perdidos.infrastructure.CategoriaRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.ItemRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.LocalRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.UsuarioRepository;

@Service 
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoriaRepository categoriaRepository;
    private final LocalRepository localRepository;
    private final UsuarioRepository usuarioRepository;
    
    // CONSTRUTOR: Injeção de Dependência
    public ItemService(ItemRepository itemRepository, CategoriaRepository categoriaRepository, LocalRepository localRepository, UsuarioRepository usuarioRepository) { 
        this.itemRepository = itemRepository;
        this.categoriaRepository = categoriaRepository;
        this.localRepository = localRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // --- MÉTODOS DE CRIAÇÃO, BUSCA E FEED EXISTENTES ---

    /**
     * Caso de Uso [001]: Registrar Item (RF02.1).
     */
    @Transactional
    public Item registrarNovoItem(ItemRequest request, Long idUsuario) {
        
        // 1. Validar se Categoria existe
        var categoria = categoriaRepository.findById(request.getIdCategoria())
            .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada com ID: " + request.getIdCategoria()));
        
        // 2. Validar se Local existe
        var local = localRepository.findById(request.getIdLocal())
            .orElseThrow(() -> new IllegalArgumentException("Local não encontrado com ID: " + request.getIdLocal()));
        
        // 3. Carregar o usuário completo do banco de dados
        var usuario = usuarioRepository.findById(idUsuario)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + idUsuario));
        
        // 4. Implementação da Regra de Negócio RB04 (Limite de 5 itens PERDIDOS)
        if (request.getStatus() == StatusRegistro.PERDIDO) {
            long countAtivo = itemRepository.countByUsuario_IdAndStatus(
                idUsuario, StatusRegistro.PERDIDO);

            if (countAtivo >= 5) {
                // Lança exceção de negócio
                throw new RuntimeException("Limite de 5 itens perdidos ativos atingido.");
            }
        }
        
        // 5. Mapeamento e Criação da Entidade
        Item novoItem = new Item();
        novoItem.setTitulo(request.getTitulo());
        novoItem.setDescricao(request.getDescricao());
        novoItem.setStatus(request.getStatus());
        novoItem.setCategoria(categoria);
        novoItem.setLocal(local);
        novoItem.setDataOcorrencia(request.getDataOcorrencia());
        novoItem.setUrlFoto(request.getUrlFoto());
        novoItem.setUsuario(usuario);

        // 6. Salva o item
        Item itemPersistido = itemRepository.save(novoItem);

        // TODO: Lógica de Notificação (RF05.1: e-mail de confirmação)
        
        // 7. Retorna o item persistido
        return itemPersistido;
    }

    /**
     * Caso de Uso [002]: Buscar e Filtrar Itens (RF04.2, RF04.3).
     */
    public List<Item> buscarItens(String termo, String categoria, String local, LocalDate dataApos) {
        
        // Formata o termo para a sintaxe tsquery do PostgreSQL, garantindo que o Full-Text Search funcione.
        String termoFormatado = termo != null ? termo.trim().replaceAll("\\s+", " & ") : null;
        
        // Executa a busca otimizada no repositório (Full-Text Search)
        return itemRepository.searchByFullTextAndFilters(termoFormatado, categoria, local, dataApos);
    }
    /**
     * Feed principal (RF04.1). Retorna os últimos itens ENCONTRADOS.
     */
    public List<Item> getFeedPrincipal() {
        return itemRepository.findByStatusOrderByDataOcorrenciaDesc(StatusRegistro.ENCONTRADO);
    }

    // --- NOVOS MÉTODOS CRUD COMPLETOS ---

    /**
     * Retorna um item por ID (Read Específico).
     */
    public Optional<Item> buscarPorId(Long id) {
        return itemRepository.findById(id);
    }

    /**
     * Retorna todos os itens (lista completa). Útil para endpoints de listagem.
     */
    public List<Item> listarTodos() {
        return itemRepository.findAll();
    }

    /**
     * Busca paginada de itens com suporte a filtros e ordenação.
     * @param pageable Configuração de paginação (page, size, sort)
     * @return Page contendo itens, totalElements, totalPages, etc.
     */
    public Page<Item> listarComPaginacao(Pageable pageable) {
        return itemRepository.findAll(pageable);
    }

    /**
     * Busca paginada por status.
     * @param status O status a filtrar (PERDIDO ou ENCONTRADO)
     * @param pageable Configuração de paginação
     * @return Page contendo itens com o status especificado
     */
    public Page<Item> buscarPorStatusComPaginacao(StatusRegistro status, Pageable pageable) {
        return itemRepository.findByStatus(status, pageable);
    }

    /**
     * Busca paginada por categoria.
     * @param categoriaId ID da categoria
     * @param pageable Configuração de paginação
     * @return Page contendo itens da categoria
     */
    public Page<Item> buscarPorCategoriaComPaginacao(Long categoriaId, Pageable pageable) {
        return itemRepository.findByCategoria_Id(categoriaId, pageable);
    }

    /**
     * Busca paginada por local.
     * @param localId ID do local
     * @param pageable Configuração de paginação
     * @return Page contendo itens do local
     */
    public Page<Item> buscarPorLocalComPaginacao(Long localId, Pageable pageable) {
        return itemRepository.findByLocal_Id(localId, pageable);
    }

    /**
     * Busca paginada por usuário.
     * @param usuarioId ID do usuário
     * @param pageable Configuração de paginação
     * @return Page contendo itens registrados pelo usuário
     */
    public Page<Item> buscarPorUsuarioComPaginacao(Long usuarioId, Pageable pageable) {
        return itemRepository.findByUsuario_Id(usuarioId, pageable);
    }

    /**
     * Busca por texto livre em título e descrição com paginação.
     * @param termo Termo de busca
     * @param pageable Configuração de paginação
     * @return Page contendo itens que correspondem à busca
     */
    public Page<Item> buscarPorTextoComPaginacao(String termo, Pageable pageable) {
        return itemRepository.searchByTituloOrDescricao(termo, pageable);
    }

    /**
     * Atualiza um item existente (Update).
     * @param id O ID do item a ser atualizado.
     * @param request Os novos dados do item.
     * @param idUsuario O ID do usuário logado (para verificação de posse).
     * @param perfil O perfil do usuário logado (para bypass de ADMIN).
     * @return O item atualizado.
     */
    @Transactional
    public Item atualizarItem(Long id, ItemRequest request, Long idUsuario, String perfil) { // <-- Assinatura Corrigida
        Item itemExistente = itemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));
        
        // REGRA DE SEGURANÇA: Administradores podem alterar.
        if (!perfil.equals("ADMIN")) { // Verifica se NÃO é ADMIN
            // REGRA DE POSSE: Usuários comuns só podem alterar seus próprios itens.
            if (!itemExistente.getIdUsuarioRegistro().equals(idUsuario)) {
                throw new SecurityException("Você não tem permissão para alterar este item.");
            }
        }
        
        // Valida categoria
        var categoria = categoriaRepository.findById(request.getIdCategoria())
            .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada com ID: " + request.getIdCategoria()));
        
        // Valida local
        var local = localRepository.findById(request.getIdLocal())
            .orElseThrow(() -> new IllegalArgumentException("Local não encontrado com ID: " + request.getIdLocal()));
        
        // Atualiza os campos
        itemExistente.setTitulo(request.getTitulo());
        itemExistente.setDescricao(request.getDescricao());
        itemExistente.setCategoria(categoria);
        itemExistente.setLocal(local);
        itemExistente.setUrlFoto(request.getUrlFoto());
        
        // Salva o item
        Item itemAtualizado = itemRepository.save(itemExistente);
        
        // Carrega o usuário completo para evitar problemas de serialização com LAZY loading
        if (itemAtualizado.getUsuario() != null) {
            usuarioRepository.findById(itemAtualizado.getUsuario().getId())
                .ifPresent(usuarioCarregado -> itemAtualizado.setUsuario(usuarioCarregado));
        }
        
        return itemAtualizado;
    }

    /**
     * Deleta um item (Delete).
     * @param id O ID do item a ser deletado.
     * @param idUsuario O ID do usuário logado (para verificação de posse).
     * @param perfil O perfil do usuário logado (para bypass de ADMIN).
     */
    @Transactional
    public void deletarItem(Long id, Long idUsuario, String perfil) { // <-- Assinatura Corrigida
        Item item = itemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));

        // REGRA DE SEGURANÇA: Administradores sempre podem deletar (Bypass de posse).
        if (perfil.equals("ADMIN")) {
            itemRepository.delete(item);
            return;
        }

        // REGRA DE POSSE: Usuários comuns só podem deletar seus próprios itens.
        if (!item.getIdUsuarioRegistro().equals(idUsuario)) {
             throw new SecurityException("Você não tem permissão para deletar este item.");
        }

        itemRepository.delete(item);
    }
}