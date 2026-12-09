package com.organizacaofinanceira.service;

import com.organizacaofinanceira.dto.TransacaoDTO;
import com.organizacaofinanceira.exception.NaoEncontradoException;
import com.organizacaofinanceira.model.*;
import com.organizacaofinanceira.repository.TransacaoRepository;
import com.organizacaofinanceira.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** CRUD de transações + totais. */
@Service
public class FinanceiroService {
    private static final LocalDate INICIO = LocalDate.of(1900, 1, 1);
    private static final LocalDate FIM = LocalDate.of(9999, 12, 31);

    private final TransacaoRepository repository;
    private final UsuarioRepository usuarioRepository;

    public FinanceiroService(TransacaoRepository repository, UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    // ---------- CREATE ----------
    @Transactional
    public Transacao registrar(Long usuarioId, TransacaoDTO.Request r) {
        Usuario u = usuarioRepository.getReferenceById(usuarioId);
        LocalDate data = r.data() == null ? LocalDate.now() : r.data();
        Transacao t = switch (r.tipo()) {
            case RECEITA -> new Receita(u, r.descricao(), r.valor(), data);
            case DESPESA -> new Despesa(u, r.descricao(), r.valor(), data);
        };
        return repository.save(t);
    }

    // ---------- READ ----------
    @Transactional(readOnly = true)
    public Page<Transacao> listar(Long usuarioId, LocalDate de, LocalDate ate, Pageable pageable) {
        return repository.findByUsuarioIdAndDataBetween(usuarioId,
                de == null ? INICIO : de, ate == null ? FIM : ate, pageable);
    }

    @Transactional(readOnly = true)
    public Transacao buscar(Long usuarioId, Long id) {
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Transação #" + id + " não encontrada."));
    }

    // ---------- UPDATE ----------
    @Transactional
    public Transacao atualizar(Long usuarioId, Long id, TransacaoDTO.UpdateRequest r) {
        Transacao t = buscar(usuarioId, id);
        t.atualizar(r.descricao(), r.valor(), r.data() == null ? t.getData() : r.data());
        return t;                                   // salvo automaticamente ao fim da transação
    }

    // ---------- DELETE ----------
    @Transactional
    public void excluir(Long usuarioId, Long id) {
        repository.delete(buscar(usuarioId, id));
    }

    // ---------- Totais ----------
    @Transactional(readOnly = true)
    public BigDecimal totalGanhos(Long usuarioId) {
        BigDecimal v = repository.somaReceitas(usuarioId);
        return v == null ? BigDecimal.ZERO : v;
    }

    @Transactional(readOnly = true)
    public BigDecimal totalGastos(Long usuarioId) {
        BigDecimal v = repository.somaDespesas(usuarioId);
        return v == null ? BigDecimal.ZERO : v;
    }

    public static String situacao(BigDecimal saldo) {
        return switch (saldo.signum()) {
            case 1  -> "Você está GANHANDO mais do que gasta.";
            case -1 -> "Você está GASTANDO mais do que ganha!";
            default -> "Ganhos e gastos empatados.";
        };
    }
}
