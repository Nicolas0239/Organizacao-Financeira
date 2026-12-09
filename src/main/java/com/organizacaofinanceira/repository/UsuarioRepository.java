package com.organizacaofinanceira.repository;

import com.organizacaofinanceira.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** O Spring gera a implementação: save, findById, findAll, delete... + os métodos derivados abaixo. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}
