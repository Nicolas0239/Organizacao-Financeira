package com.organizacaofinanceira.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DESPESA")
public class Despesa extends Transacao {

    protected Despesa() { }

    public Despesa(Usuario usuario, String descricao, BigDecimal valor, LocalDate data) {
        super(usuario, descricao, valor, data);
    }

    @Override public String getTipo() { return "DESPESA"; }
    @Override public BigDecimal getValorComSinal() { return getValor().negate(); }
}
