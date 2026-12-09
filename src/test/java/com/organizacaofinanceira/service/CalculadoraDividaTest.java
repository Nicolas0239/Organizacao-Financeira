package com.organizacaofinanceira.service;

import com.organizacaofinanceira.model.Divida.Sistema;
import com.organizacaofinanceira.service.CalculadoraDivida.Parcela;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraDividaTest {
    private static final BigDecimal PV = new BigDecimal("10000");
    private static final BigDecimal TAXA = new BigDecimal("0.02");

    private static void igual(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " mas foi " + real);
    }

    @Test
    void tabelaPrice() {
        List<Parcela> t = CalculadoraDivida.tabela(PV, TAXA, 12, Sistema.PRICE);
        assertEquals(12, t.size());
        igual("945.60", t.get(0).prestacao());
        igual("945.55", t.get(11).prestacao());
        igual("1347.15", CalculadoraDivida.totalJuros(t));
        igual("0", t.get(11).saldoDevedor());
    }

    @Test
    void tabelaSac() {
        List<Parcela> t = CalculadoraDivida.tabela(PV, TAXA, 12, Sistema.SAC);
        igual("1033.33", t.get(0).prestacao());
        igual("850.04", t.get(11).prestacao());
        igual("1300.00", CalculadoraDivida.totalJuros(t));
        igual("0", t.get(11).saldoDevedor());
    }

    @Test
    void atrasoCobraMultaEMora() {
        // 100 + 2% de multa + 1% a.m. proporcional a 30 dias = 103,00
        igual("103.00", CalculadoraDivida.valorComAtraso(new BigDecimal("100"), 30));
        igual("100", CalculadoraDivida.valorComAtraso(new BigDecimal("100"), 0));
    }

    @Test
    void saldoDevedorAposParcelas() {
        List<Parcela> t = CalculadoraDivida.tabela(PV, TAXA, 12, Sistema.PRICE);
        igual("10000", CalculadoraDivida.saldoDevedor(t, PV, 0));
        assertEquals(t.get(2).saldoDevedor(), CalculadoraDivida.saldoDevedor(t, PV, 3));
    }
}
