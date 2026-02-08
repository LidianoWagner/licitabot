package com.lidiano.licitabot.scheduler;

import com.lidiano.licitabot.service.LicitacaoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ResumoDiarioScheduler {

    private final LicitacaoService service;

    public ResumoDiarioScheduler(LicitacaoService service) {
        this.service = service;
    }

    // 18:00 todo dia (horário BR)
    @Scheduled(cron = "0 0 18 * * *", zone = "America/Sao_Paulo")
    public void enviarResumo() {
        service.enviarResumoDiario();
    }
}