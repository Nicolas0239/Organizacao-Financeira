package com.organizacaofinanceira.service;

import com.organizacaofinanceira.model.Divida.Sistema;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Cálculos financeiros de dívidas. Tudo em BigDecimal (nunca double para dinheiro). */
public final class CalculadoraDivida {
    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal MULTA = new BigDecimal("0.02");        // 2% de multa por atraso
    private static final BigDecimal JUROS_MORA_MES = new BigDecimal("0.01"); // 1% a.m., pro rata dia

    private CalculadoraDivida() {}

    /** Uma linha da tabela de amortização. */
    public record Parcela(int numero, BigDecimal prestacao, BigDecimal juros,
                          BigDecimal amortizacao, BigDecimal saldoDevedor) {}

    /** Tabela Price: PMT = PV * i * (1+i)^n / ((1+i)^n - 1) */
    public static BigDecimal parcelaPrice(BigDecimal principal, BigDecimal taxa, int n) {
        if (taxa.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
        }
        BigDecimal fator = BigDecimal.ONE.add(taxa).pow(n, MC);
        return principal.multiply(taxa).multiply(fator)
                .divide(fator.subtract(BigDecimal.ONE), MC)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Tabela de amortização completa (PRICE: parcela fixa | SAC: amortização fixa). */
    public static List<Parcela> tabela(BigDecimal principal, BigDecimal taxa, int n, Sistema sistema) {
        List<Parcela> tabela = new ArrayList<>();
        BigDecimal saldo = principal;
        BigDecimal pmt = sistema == Sistema.PRICE ? parcelaPrice(principal, taxa, n) : null;
        BigDecimal amortSac = principal.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);

        for (int k = 1; k <= n; k++) {
            BigDecimal juros = saldo.multiply(taxa).setScale(2, RoundingMode.HALF_UP);
            BigDecimal amort;
            if (k == n)                       amort = saldo;              // última parcela zera o saldo
            else if (sistema == Sistema.PRICE) amort = pmt.subtract(juros);
            else                               amort = amortSac;
            saldo = saldo.subtract(amort);
            tabela.add(new Parcela(k, amort.add(juros), juros, amort, saldo));
        }
        return tabela;
    }

    public static BigDecimal totalPago(List<Parcela> tabela) {
        return tabela.stream().map(Parcela::prestacao).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal totalJuros(List<Parcela> tabela) {
        return tabela.stream().map(Parcela::juros).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Saldo devedor depois de pagar 'pagas' parcelas. */
    public static BigDecimal saldoDevedor(List<Parcela> tabela, BigDecimal principal, int pagas) {
        return pagas == 0 ? principal : tabela.get(pagas - 1).saldoDevedor();
    }

    /** Parcela + multa de 2% + juros de mora de 1% ao mês (proporcional aos dias). */
    public static BigDecimal valorComAtraso(BigDecimal parcela, long diasAtraso) {
        if (diasAtraso <= 0) return parcela;
        BigDecimal multa = parcela.multiply(MULTA);
        BigDecimal mora = parcela.multiply(JUROS_MORA_MES)
                .multiply(BigDecimal.valueOf(diasAtraso))
                .divide(BigDecimal.valueOf(30), MC);
        return parcela.add(multa).add(mora).setScale(2, RoundingMode.HALF_UP);
    }
}
