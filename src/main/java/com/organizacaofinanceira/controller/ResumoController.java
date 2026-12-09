package com.organizacaofinanceira.controller;

import com.organizacaofinanceira.dto.ResumoResponse;
import com.organizacaofinanceira.security.UsuarioDetails;
import com.organizacaofinanceira.service.ResumoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {
    private final ResumoService service;

    public ResumoController(ResumoService service) {
        this.service = service;
    }

    @GetMapping
    public ResumoResponse resumo(@AuthenticationPrincipal UsuarioDetails usuario) {
        return service.resumo(usuario.getId());
    }
}
