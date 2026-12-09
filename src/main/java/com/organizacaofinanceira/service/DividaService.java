package com.organizacaofinanceira.service;

import com.organizacaofinanceira.dto.DividaDTO;
import com.organizacaofinanceira.dto.DividaDTO.Atraso;
import com.organizacaofinanceira.dto.DividaDTO.Pagamento;
import com.organizacaofinanceira.dto.DividaDTO.Quitacao;
import com.organizacaofinanceira.dto.DividaDTO.Response;
import com.organizacaofinanceira.exception.NaoEncontradoException;
import com.organizacaofinanceira.exception.RegraNegocioException;
import com.organizacaofinanceira.model.Despesa;
import com.organizacaofinanceira.model.Divida;
import com.organizacaofinanceira.model.Divida.Sistema;
import com.organizacaofinanceira.model.Usuario;
import com.organizacaofinanceira.repository.DividaRepository;
import com.organizacaofinanceira.repository.TransacaoRepository;
import com.organizacaofinanceira.repository.UsuarioRepository;
import com.organizacaofinanceira.service.CalculadoraDivida.Parcela;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** CRUD de dívidas + regras (pagamento de parcela, atraso, quitação antecipada). */
@Service
public class DividaService {
    private final DividaRepository repository;
    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public DividaService(DividaRepository repository, TransacaoRepository transacaoRepository,
                         UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ---------- CREATE ----------
    @Transactional
    public Response cadastrar(Long usuarioId, DividaDTO.Request r) {
        Usuario u = usuarioRepository.getReferenceById(usuarioId);
        Divida d = new Divida(u, r.descricao(), r.credor(), r.valorPrincipal(), r.taxaMensalPercentual(),
                r.numeroParcelas(), r.dataInicio() == null ? LocalDate.now() : r.dataInicio(),
                r.sistema() == null ? Sistema.PRICE : r.sistema());
        return detalhes(repository.save(d));
    }

    // ---------- READ ----------
    @Transactional(readOnly = true)
    public List<Response> listar(Long usuarioId) {
        return repository.findByUsuarioIdOrderByIdAsc(usuarioId).stream().map(this::detalhes).toList();
    }

    @Transactional(readOnly = true)
    public Response obter(Long usuarioId, Long id) {
        return detalhes(buscar(usuarioId, id));
    }

    // ---------- UPDATE ----------
    @Transactional
    public Response atualizar(Long usuarioId, Long id, DividaDTO.Request r) {
        Divida d = buscar(usuarioId, id);
        LocalDate inicio = r.dataInicio() == null ? d.getDataInicio() : r.dataInicio();
        Sistema sistema = r.sistema() == null ? Sistema.PRICE : r.sistema();

        if (d.getParcelasPagas() > 0) {
            boolean mudouFinanceiro =
                    r.valorPrincipal().compareTo(d.getValorPrincipal()) != 0
                    || r.taxaMensalPercentual().compareTo(d.getTaxaMensalPercentual()) != 0
                    || r.numeroParcelas() != d.getNumeroParcelas()
                    || !inicio.equals(d.getDataInicio())
                    || sistema != d.getSistema();
            if (mudouFinanceiro) {
                throw new RegraNegocioException(
                        "Dívida com parcelas já pagas: só é possível alterar descrição e credor.");
            }
        }
        d.redefinir(r.descricao(), r.credor(), r.valorPrincipal(), r.taxaMensalPercentual(),
                r.numeroParcelas(), inicio, sistema);
        return detalhes(d);
    }

    // ---------- DELETE ----------
    @Transactional
    public void excluir(Long usuarioId, Long id) {
        repository.delete(buscar(usuarioId, id));
    }

    // ---------- Pagamento: atualiza a dívida E lança a despesa na MESMA transação ----------
    @Transactional
    public Pagamento pagarParcela(Long usuarioId, Long id) {
        Divida d = buscar(usuarioId, id);
        if (d.isQuitada()) throw new RegraNegocioException("Esta dívida já está quitada.");

        BigDecimal valor = tabela(d).get(d.getParcelasPagas()).prestacao();
        d.registrarPagamento();
        transacaoRepository.save(new Despesa(d.getUsuario(),
                String.format("Parcela %d/%d - %s", d.getParcelasPagas(), d.getNumeroParcelas(), d.getDescricao()),
                valor, LocalDate.now()));
        return new Pagamento(d.getParcelasPagas(), valor, detalhes(d));
    }

    // ---------- Cálculos ----------
    @Transactional(readOnly = true)
    public List<Parcela> amortizacao(Long usuarioId, Long id) {
        return tabela(buscar(usuarioId, id));
    }

    @Transactional(readOnly = true)
    public Atraso atraso(Long usuarioId, Long id) {
        Divida d = buscar(usuarioId, id);
        if (d.isQuitada()) throw new RegraNegocioException("Esta dívida já está quitada.");
        BigDecimal parcela = tabela(d).get(d.getParcelasPagas()).prestacao();
        LocalDate vencimento = proximoVencimento(d);
        long dias = Math.max(0, ChronoUnit.DAYS.between(vencimento, LocalDate.now()));
        BigDecimal atualizado = CalculadoraDivida.valorComAtraso(parcela, dias);
        return new Atraso(d.getParcelasPagas() + 1, vencimento, dias, parcela,
                atualizado.subtract(parcela), atualizado);
    }

    @Transactional(readOnly = true)
    public Quitacao quitacao(Long usuarioId, Long id) {
        Divida d = buscar(usuarioId, id);
        if (d.isQuitada()) throw new RegraNegocioException("Esta dívida já está quitada.");
        List<Parcela> t = tabela(d);
        List<Parcela> restantes = t.subList(d.getParcelasPagas(), t.size());
        return new Quitacao(restantes.size(),
                CalculadoraDivida.saldoDevedor(t, d.getValorPrincipal(), d.getParcelasPagas()),
                CalculadoraDivida.totalPago(restantes),
                CalculadoraDivida.totalJuros(restantes));
    }

    /** Soma do saldo devedor e das próximas parcelas das dívidas ativas. */
    @Transactional(readOnly = true)
    public Totais totais(Long usuarioId) {
        BigDecimal saldo = BigDecimal.ZERO;
        BigDecimal parcelas = BigDecimal.ZERO;
        List<Divida> ativas = repository.findAtivas(usuarioId);
        for (Divida d : ativas) {
            List<Parcela> t = tabela(d);
            saldo = saldo.add(CalculadoraDivida.saldoDevedor(t, d.getValorPrincipal(), d.getParcelasPagas()));
            parcelas = parcelas.add(t.get(d.getParcelasPagas()).prestacao());
        }
        return new Totais(ativas.size(), saldo, parcelas);
    }

    public record Totais(int ativas, BigDecimal saldoDevedorTotal, BigDecimal somaDasProximasParcelas) { }

    // ---------- internos ----------
    private Divida buscar(Long usuarioId, Long id) {
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Dívida #" + id + " não encontrada."));
    }

    private List<Parcela> tabela(Divida d) {
        return CalculadoraDivida.tabela(d.getValorPrincipal(), d.getTaxaMensal(),
                d.getNumeroParcelas(), d.getSistema());
    }

    private LocalDate proximoVencimento(Divida d) {
        return d.getDataInicio().plusMonths(d.getParcelasPagas() + 1L);
    }

    private Response detalhes(Divida d) {
        List<Parcela> t = tabela(d);
        boolean quitada = d.isQuitada();
        return new Response(d.getId(), d.getDescricao(), d.getCredor(), d.getSistema(),
                d.getValorPrincipal(), d.getTaxaMensalPercentual(),
                d.getNumeroParcelas(), d.getParcelasPagas(), d.getParcelasRestantes(), quitada,
                quitada ? null : t.get(d.getParcelasPagas()).prestacao(),
                quitada ? null : proximoVencimento(d),
                CalculadoraDivida.saldoDevedor(t, d.getValorPrincipal(), d.getParcelasPagas()),
                CalculadoraDivida.totalPago(t), CalculadoraDivida.totalJuros(t));
    }
}
