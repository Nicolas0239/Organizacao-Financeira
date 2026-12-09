package com.organizacaofinanceira.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextoUtilTest {
    @Test
    void validaCpf() {
        assertTrue(TextoUtil.cpfValido("529.982.247-25"));
        assertFalse(TextoUtil.cpfValido("111.111.111-11"));
        assertFalse(TextoUtil.cpfValido("123"));
    }

    @Test
    void formataEMascaraCpf() {
        assertEquals("529.982.247-25", TextoUtil.formatarCpf("52998224725"));
        assertEquals("***.982.247-**", TextoUtil.mascararCpf("52998224725"));
    }

    @Test
    void capitalizaNome() {
        assertEquals("João Da Silva", TextoUtil.capitalizarNome("  joão   da SILVA "));
    }

    @Test
    void validaEmailESenha() {
        assertTrue(TextoUtil.emailValido("maria@email.com"));
        assertFalse(TextoUtil.emailValido("maria@"));
        assertTrue(TextoUtil.senhaForte("abc123"));
        assertFalse(TextoUtil.senhaForte("abcdef"));
    }
}
