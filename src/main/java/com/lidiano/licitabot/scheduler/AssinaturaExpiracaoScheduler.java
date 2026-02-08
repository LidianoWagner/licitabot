package com.lidiano.licitabot.scheduler;

import com.lidiano.licitabot.service.AssinaturaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AssinaturaExpiracaoScheduler {

    private final AssinaturaService assinaturaService;

    public AssinaturaExpiracaoScheduler(AssinaturaService assinaturaService) {
        this.assinaturaService = assinaturaService;
    }

    // roda a cada 10 minutos
    @Scheduled(fixedDelay = 600_000)
    public void verificarExpiracoes() {
        assinaturaService.expirarVencidas();
    }
}