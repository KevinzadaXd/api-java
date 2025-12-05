package com.achadosperdidos.achados_e_perdidos.application;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.achadosperdidos.achados_e_perdidos.domain.Categoria;
import com.achadosperdidos.achados_e_perdidos.infrastructure.CategoriaRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.ItemRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ItemRepository itemRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ItemRepository itemRepository) {
        this.categoriaRepository = categoriaRepository;
        this.itemRepository = itemRepository;
    }

    /**
     * Cria uma nova categoria, verificando a duplicidade.
     */
    @Transactional
    public Categoria criarCategoria(Categoria categoria) {
        // Validação de duplicidade
        if (categoriaRepository.findByNomeIgnoreCase(categoria.getNome()).isPresent()) {
            throw new IllegalArgumentException("A categoria '" + categoria.getNome() + "' já existe.");
        }
        return categoriaRepository.save(categoria);
    }

    /**
     * Lista todas as categorias.
     */
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    /**
     * Busca categoria por ID.
     */
    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    /**
     * Atualiza uma categoria existente.
     */
    @Transactional
    public Categoria atualizarCategoria(Long id, Categoria categoriaAtualizada) {
        return categoriaRepository.findById(id)
                .map(categoria -> {
                    categoria.setNome(categoriaAtualizada.getNome());
                    return categoriaRepository.save(categoria);
                })
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada com ID: " + id));
    }

    /**
     * Deleta uma categoria por ID.
     * Validação: Não permite deletar se houver itens usando esta categoria (integridade referencial).
     */
    @Transactional
    public void deletarCategoria(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new IllegalArgumentException("Categoria não encontrada com ID: " + id);
        }
        
        // Verifica integridade referencial: se há itens usando esta categoria
        long itemsComEstaCategoria = itemRepository.countByCategoria_Id(id);
        if (itemsComEstaCategoria > 0) {
            throw new IllegalArgumentException(
                "Não é possível deletar a categoria. Existem " + itemsComEstaCategoria + 
                " item(ns) usando esta categoria."
            );
        }
        
        categoriaRepository.deleteById(id);
    }
}