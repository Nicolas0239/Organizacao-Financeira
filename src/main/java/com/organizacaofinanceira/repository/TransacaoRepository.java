package com.organizacaofinanceira.repository;

import com.organizacaofinanceira.model.Transacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    // Consulta derivada do nome do método + paginação
    Page<Transacao> findByUsuarioIdAndDataBetween(Long usuarioId, LocalDate de, LocalDate ate, Pageable pageable);

    // Sempre filtra pelo dono: um usuário nunca acessa dados de outro
    Optional<Transacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    // Consultas JPQL (retornam null quando não há registros)
    @Query("select sum(t.valor) from Receita t where t.usuario.id = :uid")
    BigDecimal somaReceitas(@Param("uid") Long usuarioId);

    @Query("select sum(t.valor) from Despesa t where t.usuario.id = :uid")
    BigDecimal somaDespesas(@Param("uid") Long usuarioId);
}
