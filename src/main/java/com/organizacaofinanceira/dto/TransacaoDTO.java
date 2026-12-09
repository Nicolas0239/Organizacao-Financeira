package com.organizacaofinanceira.dto;

import com.organizacaofinanceira.model.TipoTransacao;
import com.organizacaofinanceira.model.Transacao;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TransacaoDTO {
    private TransacaoDTO() { }

    public record Request(
            @NotNull TipoTransacao tipo,
            @NotBlank @Size(max = 200) String descricao,
            @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valor,
            LocalDate data) { }

    /** No PUT o tipo não muda (uma receita continua receita). */
    public record UpdateRequest(
            @NotBlank @Size(max = 200) String descricao,
            @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valor,
            LocalDate data) { }

    public record Response(Long id, String tipo, String descricao, BigDecimal valor, LocalDate data) {
        public static Response de(Transacao t) {
            return new Response(t.getId(), t.getTipo(), t.getDescricao(), t.getValor(), t.getData());
        }
    }
}
