package com.achadosperdidos.achados_e_perdidos.domain;

/**
 * Define os perfis de usuário com permissões distintas, conforme RF01.3.
 */
public enum Perfil {
    
    /**
     * Usuário padrão, pode registrar, buscar e usar o chat anônimo.
     */
    USUARIO, 
    
    /**
     * Administrador/Moderador, responsável por gerenciar Categorias, Locais e moderar conteúdo.
     */
    ADMIN 
}