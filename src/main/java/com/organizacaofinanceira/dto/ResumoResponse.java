package com.organizacaofinanceira.dto;

import java.math.BigDecimal;

public record ResumoResponse(
        BigDecimal totalGanhos, BigDecimal totalGastos, BigDecimal saldo, String situacao,
        int dividasAtivas, BigDecimal saldoDevedorTotal, BigDecimal somaDasProximasParcelas) { }
