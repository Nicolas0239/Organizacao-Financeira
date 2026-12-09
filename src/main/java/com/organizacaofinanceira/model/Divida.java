package com.organizacaofinanceira.model;

import com.organizacaofinanceira.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

@Entity
@Table(name = "divida")
public class Divida {

    public enum Sistema { PRICE, SAC }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 120)
    private String descricao;

    @Column(length = 120)
    private String credor;

    @Column(name = "valor_principal", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorPrincipal;

    @Column(name = "taxa_mensal_percentual", nullable = false, precision = 7, scale = 4)
    private BigDecimal taxaMensalPercentual;       // 1.99 significa 1,99% ao mês

    @Column(name = "numero_parcelas", nullable = false)
    private int numeroParcelas;

    @Column(name = "parcelas_pagas", nullable = false)
    private int parcelasPagas;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;                  // a 1ª parcela vence 1 mês depois

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Sistema sistema;

    protected Divida() { }

    public Divida(Usuario usuario, String descricao, String credor, BigDecimal valorPrincipal,
                  BigDecimal taxaMensalPercentual, int numeroParcelas, LocalDate dataInicio, Sistema sistema) {
        this.usuario = usuario;
        this.parcelasPagas = 0;
        redefinir(descricao, credor, valorPrincipal, taxaMensalPercentual, numeroParcelas, dataInicio, sistema);
    }

    /** Altera os dados da dívida validando as regras. */
    public final void redefinir(String descricao, String credor, BigDecimal valorPrincipal,
                                BigDecimal taxaMensalPercentual, int numeroParcelas,
                                LocalDate dataInicio, Sistema sistema) {
        if (descricao == null || descricao.isBlank())
            throw new RegraNegocioException("A descrição da dívida não pode ser vazia.");
        if (valorPrincipal == null || valorPrincipal.signum() <= 0)
            throw new RegraNegocioException("O valor da dívida deve ser maior que zero.");
        if (taxaMensalPercentual == null || taxaMensalPercentual.signum() < 0
                || taxaMensalPercentual.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new RegraNegocioException("A taxa mensal deve estar entre 0 e 100 (%).");
        if (numeroParcelas < 1 || numeroParcelas > 600)
            throw new RegraNegocioException("O número de parcelas deve estar entre 1 e 600.");
        if (numeroParcelas < parcelasPagas)
            throw new RegraNegocioException("O número de parcelas não pode ser menor que as já pagas.");
        if (dataInicio == null || sistema == null)
            throw new RegraNegocioException("Informe a data de início e o sistema (PRICE ou SAC).");

        this.descricao = descricao.trim();
        this.credor = credor == null ? "" : credor.trim();
        this.valorPrincipal = valorPrincipal;
        this.taxaMensalPercentual = taxaMensalPercentual;
        this.numeroParcelas = numeroParcelas;
        this.dataInicio = dataInicio;
        this.sistema = sistema;
    }

    /** Registra o pagamento da próxima parcela. */
    public void registrarPagamento() {
        if (isQuitada()) throw new RegraNegocioException("Esta dívida já está quitada.");
        parcelasPagas++;
    }

    /** Taxa em forma decimal: 1.99 (%) -> 0.0199 */
    public BigDecimal getTaxaMensal() {
        return taxaMensalPercentual.divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
    }

    public boolean isQuitada() { return parcelasPagas >= numeroParcelas; }
    public int getParcelasRestantes() { return numeroParcelas - parcelasPagas; }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getDescricao() { return descricao; }
    public String getCredor() { return credor; }
    public BigDecimal getValorPrincipal() { return valorPrincipal; }
    public BigDecimal getTaxaMensalPercentual() { return taxaMensalPercentual; }
    public int getNumeroParcelas() { return numeroParcelas; }
    public int getParcelasPagas() { return parcelasPagas; }
    public LocalDate getDataInicio() { return dataInicio; }
    public Sistema getSistema() { return sistema; }
}
