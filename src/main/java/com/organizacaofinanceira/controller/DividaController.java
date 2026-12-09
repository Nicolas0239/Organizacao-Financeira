package com.organizacaofinanceira.controller;

import com.organizacaofinanceira.dto.DividaDTO;
import com.organizacaofinanceira.security.UsuarioDetails;
import com.organizacaofinanceira.service.CalculadoraDivida.Parcela;
import com.organizacaofinanceira.service.DividaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de dívidas + cálculos. */
@RestController
@RequestMapping("/api/dividas")
public class DividaController {
    private final DividaService service;

    public DividaController(DividaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DividaDTO.Response> listar(@AuthenticationPrincipal UsuarioDetails usuario) {
        return service.listar(usuario.getId());
    }

    @GetMapping("/{id}")
    public DividaDTO.Response obter(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return service.obter(usuario.getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DividaDTO.Response criar(@AuthenticationPrincipal UsuarioDetails usuario,
                                    @Valid @RequestBody DividaDTO.Request request) {
        return service.cadastrar(usuario.getId(), request);
    }

    @PutMapping("/{id}")
    public DividaDTO.Response atualizar(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id,
                                        @Valid @RequestBody DividaDTO.Request request) {
        return service.atualizar(usuario.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        service.excluir(usuario.getId(), id);
    }

    // ---------- cálculos ----------
    @GetMapping("/{id}/amortizacao")
    public List<Parcela> amortizacao(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return service.amortizacao(usuario.getId(), id);
    }

    @PostMapping("/{id}/pagar")
    public DividaDTO.Pagamento pagar(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return service.pagarParcela(usuario.getId(), id);
    }

    @GetMapping("/{id}/atraso")
    public DividaDTO.Atraso atraso(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return service.atraso(usuario.getId(), id);
    }

    @GetMapping("/{id}/quitacao")
    public DividaDTO.Quitacao quitacao(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return service.quitacao(usuario.getId(), id);
    }
}
