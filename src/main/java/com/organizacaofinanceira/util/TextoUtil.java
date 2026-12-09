package com.organizacaofinanceira.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Manipulação e validação de Strings. */
public final class TextoUtil {
    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private TextoUtil() {}

    public static boolean vazio(String s) {
        return s == null || s.isBlank();
    }

    public static boolean emailValido(String email) {
        return !vazio(email) && EMAIL.matcher(email.trim()).matches();
    }

    /** "  joão   da SILVA " -> "João Da Silva" */
    public static String capitalizarNome(String nome) {
        String[] partes = nome.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : partes) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    /** Deixa só os dígitos: "123.456.789-09" -> "12345678909" */
    public static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** "12345678909" -> "123.456.789-09" */
    public static String formatarCpf(String cpf) {
        String d = somenteDigitos(cpf);
        return String.format("%s.%s.%s-%s",
                d.substring(0, 3), d.substring(3, 6), d.substring(6, 9), d.substring(9));
    }

    /** "12345678909" -> "***.456.789-**" (exibe sem expor tudo) */
    public static String mascararCpf(String cpf) {
        String d = somenteDigitos(cpf);
        return "***." + d.substring(3, 6) + "." + d.substring(6, 9) + "-**";
    }

    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) return false;
        return digito(d, 9) == d.charAt(9) - '0' && digito(d, 10) == d.charAt(10) - '0';
    }

    private static int digito(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /** Remove acentos: "açúcar" -> "acucar" (útil para buscas). */
    public static String semAcentos(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** Senha com 6+ caracteres, contendo letras e números. */
    public static boolean senhaForte(String senha) {
        return senha != null && senha.length() >= 6
                && senha.chars().anyMatch(Character::isDigit)
                && senha.chars().anyMatch(Character::isLetter);
    }

    /** Repete um caractere n vezes (para linhas do extrato). */
    public static String linha(char c, int n) {
        return String.valueOf(c).repeat(n);
    }
}
