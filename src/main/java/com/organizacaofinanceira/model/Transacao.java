package com.organizacaofinanceira.model;

import com.organizacaofinanceira.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Classe abstrata mapeada com herança JPA (SINGLE_TABLE):
 * Receita e Despesa ficam na mesma tabela, diferenciadas pela coluna "tipo".
 */
@Entity
@Table(name = "transacao")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 10)
public abstract class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_transacao", nullable = false)
    private LocalDate data;

    protected Transacao() { }

    protected Transacao(Usuario usuario, String descricao, BigDecimal valor, LocalDate data) {
        this.usuario = usuario;
        atualizar(descricao, valor, data);
    }

    /** Altera os dados (o tipo não muda) validando as regras. */
    public final void atualizar(String descricao, BigDecimal valor, LocalDate data) {
        if (descricao == null || descricao.isBlank())
            throw new RegraNegocioException("A descrição não pode ser vazia.");
        if (valor == null || valor.signum() <= 0)
            throw new RegraNegocioException("O valor deve ser maior que zero.");
        if (data == null)
            throw new RegraNegocioException("Informe a data.");
        this.descricao = descricao.trim();
        this.valor = valor;
        this.data = data;
    }

    /** "RECEITA" ou "DESPESA". */
    public abstract String getTipo();

    /** Receita soma (+), Despesa subtrai (-). */
    public abstract BigDecimal getValorComSinal();

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getData() { return data; }
}
