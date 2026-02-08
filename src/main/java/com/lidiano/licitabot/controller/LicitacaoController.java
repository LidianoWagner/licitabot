package com.lidiano.licitabot.controller;

import com.lidiano.licitabot.model.Licitacao;
import com.lidiano.licitabot.service.LicitacaoService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/licitacoes")
public class LicitacaoController {

    private final LicitacaoService service;

    public LicitacaoController(LicitacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Licitacao criar(@RequestBody Licitacao licitacao) {
        return service.salvar(licitacao);
    }

    @GetMapping
    public Page<Licitacao> listar(@RequestParam(required = false) String uf,
                                  @RequestParam(required = false) BigDecimal valorMin,
                                  @RequestParam(required = false) String texto,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        return service.buscarComFiltros(uf, valorMin, texto, page, size);
    }

    @GetMapping("/resumo")
    public String testarResumo() {
        service.enviarResumoDiario();
        return "ok";
    }
}