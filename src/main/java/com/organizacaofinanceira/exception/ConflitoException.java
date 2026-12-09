package com.organizacaofinanceira.exception;

/** Registro duplicado ou em conflito (HTTP 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
