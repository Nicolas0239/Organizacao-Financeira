package com.organizacaofinanceira.dto;

import com.organizacaofinanceira.model.Usuario;
import com.organizacaofinanceira.util.TextoUtil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class UsuarioDTO {
    private UsuarioDTO() { }

    public record CadastroRequest(
            @NotBlank @Size(min = 3, max = 100) String nome,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank String cpf,
            @NotBlank @Size(min = 6, max = 72) String senha) { }

    public record AtualizarNomeRequest(@NotBlank @Size(min = 3, max = 100) String nome) { }

    public record Response(Long id, String nome, String email, String cpf, LocalDate dataCadastro) {
        public static Response de(Usuario u) {
            return new Response(u.getId(), u.getNome(), u.getEmail(),
                    TextoUtil.mascararCpf(u.getCpf()), u.getDataCadastro());
        }
    }
}
