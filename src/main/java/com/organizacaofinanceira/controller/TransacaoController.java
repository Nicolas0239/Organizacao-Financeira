package com.organizacaofinanceira.controller;

import com.organizacaofinanceira.dto.Pagina;
import com.organizacaofinanceira.dto.TransacaoDTO;
import com.organizacaofinanceira.security.UsuarioDetails;
import com.organizacaofinanceira.service.FinanceiroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** CRUD de transações. */
@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {
    private final FinanceiroService service;

    public TransacaoController(FinanceiroService service) {
        this.service = service;
    }

    /** GET /api/transacoes?de=2026-11-01&ate=2026-11-30&pagina=0&tamanho=20 */
    @GetMapping
    public Pagina<TransacaoDTO.Response> listar(
            @AuthenticationPrincipal UsuarioDetails usuario,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        PageRequest pageable = PageRequest.of(Math.max(0, pagina), Math.min(Math.max(1, tamanho), 100),
                Sort.by(Sort.Direction.DESC, "data", "id"));
        return Pagina.de(service.listar(usuario.getId(), de, ate, pageable).map(TransacaoDTO.Response::de));
    }

    @GetMapping("/{id}")
    public TransacaoDTO.Response buscar(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        return TransacaoDTO.Response.de(service.buscar(usuario.getId(), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransacaoDTO.Response criar(@AuthenticationPrincipal UsuarioDetails usuario,
                                       @Valid @RequestBody TransacaoDTO.Request request) {
        return TransacaoDTO.Response.de(service.registrar(usuario.getId(), request));
    }

    @PutMapping("/{id}")
    public TransacaoDTO.Response atualizar(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id,
                                           @Valid @RequestBody TransacaoDTO.UpdateRequest request) {
        return TransacaoDTO.Response.de(service.atualizar(usuario.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UsuarioDetails usuario, @PathVariable Long id) {
        service.excluir(usuario.getId(), id);
    }
}
