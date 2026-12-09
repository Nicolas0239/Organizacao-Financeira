package com.organizacaofinanceira.repository;

import com.organizacaofinanceira.model.Divida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DividaRepository extends JpaRepository<Divida, Long> {

    List<Divida> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<Divida> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("select d from Divida d where d.usuario.id = :uid and d.parcelasPagas < d.numeroParcelas")
    List<Divida> findAtivas(@Param("uid") Long usuarioId);
}
