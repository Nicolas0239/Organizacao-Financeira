package com.organizacaofinanceira.controller;

import com.organizacaofinanceira.dto.UsuarioDTO;
import com.organizacaofinanceira.security.UsuarioDetails;
import com.organizacaofinanceira.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    /** Cadastro (rota pública). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO.Response cadastrar(@Valid @RequestBody UsuarioDTO.CadastroRequest request) {
        return UsuarioDTO.Response.de(service.cadastrar(request));
    }

    /** Informações do usuário logado. */
    @GetMapping("/me")
    public UsuarioDTO.Response perfil(@AuthenticationPrincipal UsuarioDetails usuario) {
        return UsuarioDTO.Response.de(service.buscar(usuario.getId()));
    }

    @PutMapping("/me")
    public UsuarioDTO.Response alterarNome(@AuthenticationPrincipal UsuarioDetails usuario,
                                           @Valid @RequestBody UsuarioDTO.AtualizarNomeRequest request) {
        return UsuarioDTO.Response.de(service.alterarNome(usuario.getId(), request.nome()));
    }
}
