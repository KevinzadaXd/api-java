package com.achadosperdidos.achados_e_perdidos.application;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.achadosperdidos.achados_e_perdidos.domain.Local;
import com.achadosperdidos.achados_e_perdidos.infrastructure.ItemRepository;
import com.achadosperdidos.achados_e_perdidos.infrastructure.LocalRepository;

@Service
public class LocalService {

    private final LocalRepository localRepository;
    private final ItemRepository itemRepository;

    public LocalService(LocalRepository localRepository, ItemRepository itemRepository) {
        this.localRepository = localRepository;
        this.itemRepository = itemRepository;
    }

    /**
     * Cria um novo local, verificando a duplicidade.
     */
    @Transactional
    public Local criarLocal(Local local) {
        if (localRepository.findByNomeIgnoreCase(local.getNome()).isPresent()) {
            throw new IllegalArgumentException("O local '" + local.getNome() + "' já existe.");
        }
        return localRepository.save(local);
    }

    /**
     * Lista todos os locais.
     */
    public List<Local> listarTodos() {
        return localRepository.findAll();
    }

    /**
     * Busca local por ID.
     */
    public Optional<Local> buscarPorId(Long id) {
        return localRepository.findById(id);
    }

    /**
     * Atualiza um local existente.
     */
    @Transactional
    public Local atualizarLocal(Long id, Local localAtualizado) {
        return localRepository.findById(id)
                .map(local -> {
                    local.setNome(localAtualizado.getNome());
                    return localRepository.save(local);
                })
                .orElseThrow(() -> new IllegalArgumentException("Local não encontrado com ID: " + id));
    }

    /**
     * Deleta um local por ID.
     * Validação: Não permite deletar se houver itens usando este local (integridade referencial).
     */
    @Transactional
    public void deletarLocal(Long id) {
        if (!localRepository.existsById(id)) {
            throw new IllegalArgumentException("Local não encontrado com ID: " + id);
        }
        
        // Verifica integridade referencial: se há itens usando este local
        long itemsComEsteLocal = itemRepository.countByLocal_Id(id);
        if (itemsComEsteLocal > 0) {
            throw new IllegalArgumentException(
                "Não é possível deletar o local. Existem " + itemsComEsteLocal + 
                " item(ns) usando este local."
            );
        }
        
        localRepository.deleteById(id);
    }
}