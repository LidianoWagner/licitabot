package com.lidiano.licitabot.service;

import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.model.Assinatura;
import com.lidiano.licitabot.repository.AssinaturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssinaturaService {

    private static final Logger log = LoggerFactory.getLogger(AssinaturaService.class);

    private final AssinaturaRepository repository;
    private final TelegramClient telegramClient;

    public AssinaturaService(AssinaturaRepository repository, TelegramClient telegramClient) {
        this.repository = repository;
        this.telegramClient = telegramClient;
    }

    /**
     * Ativa ou renova assinatura por X dias
     */
    public void ativarOuRenovar(Long userId, int dias) {

        LocalDateTime agora = LocalDateTime.now();

        Assinatura ass = repository.findByUserId(userId)
                .orElseGet(() -> {
                    Assinatura a = new Assinatura();
                    a.setUserId(userId);
                    return a;
                });

        ass.setAtiva(true);
        ass.setInicio(agora);

        if (ass.getVencimento() != null && ass.getVencimento().isAfter(agora)) {
            ass.setVencimento(ass.getVencimento().plusDays(dias));
        } else {
            ass.setVencimento(agora.plusDays(dias));
        }

        repository.save(ass);

        telegramClient.sendTo(userId,
                "<b>✅ Assinatura ativada</b>\n" +
                        "Válida até: <b>" + ass.getVencimento() + "</b>");
    }

    /**
     * Expira e remove do canal pago
     */
    public void expirarVencidas() {

        LocalDateTime agora = LocalDateTime.now();
        List<Assinatura> vencidas =
                repository.findByAtivaTrueAndVencimentoBefore(agora);

        for (Assinatura ass : vencidas) {
            ass.setAtiva(false);
            repository.save(ass);

            telegramClient.kickFromPaid(ass.getUserId());
            telegramClient.sendTo(ass.getUserId(),
                    "<b>⛔ Assinatura vencida</b>\n" +
                            "Seu acesso ao canal premium foi encerrado.");

            log.info("Assinatura expirada e usuário removido: {}", ass.getUserId());
        }
    }

    public boolean isAtiva(Long userId) {
        return repository.findByUserId(userId)
                .map(Assinatura::isAtiva)
                .orElse(false);
    }
}