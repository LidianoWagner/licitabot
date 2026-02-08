package com.lidiano.licitabot.scheduler;

import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.model.Assinatura;
import com.lidiano.licitabot.repository.AssinaturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AssinaturaScheduler {

    private static final Logger log = LoggerFactory.getLogger(AssinaturaScheduler.class);

    private final AssinaturaRepository repo;
    private final TelegramClient telegramClient;

    public AssinaturaScheduler(AssinaturaRepository repo, TelegramClient telegramClient) {
        this.repo = repo;
        this.telegramClient = telegramClient;
    }

    // todo dia 09:00 (horário do servidor)
    @Scheduled(cron = "0 0 9 * * *")
    public void expirarAssinaturas() {
        LocalDateTime agora = LocalDateTime.now();
        List<Assinatura> vencidas = repo.findByAtivaTrueAndVencimentoBefore(agora);

        for (Assinatura a : vencidas) {
            try {
                telegramClient.kickFromPaid(a.getUserId());
                a.setAtiva(false);
                repo.save(a);

                telegramClient.sendTo(a.getUserId(), """
                        <b>⛔ Assinatura expirada</b>
                        Seu acesso ao canal foi removido.
                        Para renovar, fale comigo e faça o pagamento mensal.
                        """);

                log.info("Assinatura expirada: userId={} vencimento={}", a.getUserId(), a.getVencimento());
            } catch (Exception e) {
                log.error("Falha ao expirar userId={}", a.getUserId(), e);
            }
        }
    }
}