package com.organizacaofinanceira.dto;

import com.organizacaofinanceira.model.Divida.Sistema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DividaDTO {
    private DividaDTO() { }

    public record Request(
            @NotBlank @Size(max = 120) String descricao,
            @Size(max = 120) String credor,
            @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valorPrincipal,
            @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 4) BigDecimal taxaMensalPercentual,
            @NotNull @Min(1) @Max(600) Integer numeroParcelas,
            LocalDate dataInicio,
            Sistema sistema) { }

    public record Response(
            Long id, String descricao, String credor, Sistema sistema,
            BigDecimal valorPrincipal, BigDecimal taxaMensalPercentual,
            int numeroParcelas, int parcelasPagas, int parcelasRestantes, boolean quitada,
            BigDecimal valorProximaParcela, LocalDate proximoVencimento,
            BigDecimal saldoDevedor, BigDecimal totalAPagar, BigDecimal totalDeJuros) { }

    public record Atraso(int parcelaNumero, LocalDate vencimento, long diasEmAtraso,
                         BigDecimal valorOriginal, BigDecimal encargos, BigDecimal valorAtualizado) { }

    public record Quitacao(int parcelasRestantes, BigDecimal valorParaQuitarHoje,
                           BigDecimal totalSeContinuarPagando, BigDecimal jurosEconomizados) { }

    public record Pagamento(int parcelaPaga, BigDecimal valorPago, Response divida) { }
}
