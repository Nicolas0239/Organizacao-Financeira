package com.organizacaofinanceira.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Envelope de paginação estável para o JSON. */
public record Pagina<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {
    public static <T> Pagina<T> de(Page<T> p) {
        return new Pagina<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
