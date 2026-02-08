package com.lidiano.licitabot.scheduler;

import com.lidiano.licitabot.client.PncpClient;
import com.lidiano.licitabot.service.LicitacaoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BuscaLicitacaoScheduler {

    private final PncpClient pncpClient;
    private final LicitacaoService service;

    public BuscaLicitacaoScheduler(PncpClient pncpClient, LicitacaoService service) {
        this.pncpClient = pncpClient;
        this.service = service;
    }

    @Scheduled(fixedRate = 300000) // 5 min
    public void buscarLicitacoes() {
        var resp = pncpClient.buscarLicitacoes();
        service.salvarNovas(resp);
    }
}