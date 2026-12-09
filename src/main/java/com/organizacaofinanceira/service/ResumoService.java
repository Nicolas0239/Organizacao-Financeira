package com.organizacaofinanceira.service;

import com.organizacaofinanceira.dto.ResumoResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ResumoService {
    private final FinanceiroService financeiro;
    private final DividaService dividas;

    public ResumoService(FinanceiroService financeiro, DividaService dividas) {
        this.financeiro = financeiro;
        this.dividas = dividas;
    }

    public ResumoResponse resumo(Long usuarioId) {
        BigDecimal ganhos = financeiro.totalGanhos(usuarioId);
        BigDecimal gastos = financeiro.totalGastos(usuarioId);
        BigDecimal saldo = ganhos.subtract(gastos);
        DividaService.Totais t = dividas.totais(usuarioId);
        return new ResumoResponse(ganhos, gastos, saldo, FinanceiroService.situacao(saldo),
                t.ativas(), t.saldoDevedorTotal(), t.somaDasProximasParcelas());
    }
}
