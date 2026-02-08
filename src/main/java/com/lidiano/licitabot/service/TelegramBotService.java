package com.lidiano.licitabot.service;

import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.model.Assinante;
import com.lidiano.licitabot.repository.AssinanteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TelegramBotService {

    private final TelegramClient telegramClient;
    private final AssinanteRepository assinanteRepo;

    @Value("${telegram.pagamento-url}")
    private String pagamentoUrl;

    public TelegramBotService(TelegramClient telegramClient, AssinanteRepository assinanteRepo) {
        this.telegramClient = telegramClient;
        this.assinanteRepo = assinanteRepo;
    }

    public void processarMensagem(Long chatId, Long userId, String username, String text) {
        if (text == null) return;

        String cmd = text.trim().split("\\s+")[0].toLowerCase();

        switch (cmd) {
            case "/start" -> cmdStart(chatId, userId, username);
            case "/status" -> cmdStatus(chatId, userId);
            case "/renovar" -> cmdRenovar(chatId, userId);
            case "/ajuda", "/help" -> cmdAjuda(chatId);
            default -> {
                // ignora ou responde
                telegramClient.sendDefault("Comandos: /start /status /renovar /ajuda");
            }
        }
    }

    private void cmdStart(Long chatId, Long userId, String username) {
        Assinante a = assinanteRepo.findByTelegramUserId(userId).orElseGet(() -> {
            Assinante novo = new Assinante();
            novo.setTelegramUserId(userId);
            novo.setUsername(username);
            novo.setAtivo(false);
            return assinanteRepo.save(novo);
        });

        if (a.isAtivoAgora()) {
            String link = telegramClient.createInviteLinkOneUse(600); // 10 min
            telegramClient.sendDefault("""
                    ✅ <b>Acesso liberado!</b>

                    Entre no canal PRO pelo link (válido por 1 uso e por 10 min):
                    🔗 %s

                    Use /status para ver sua validade.
                    """.formatted(link));
            return;
        }

        telegramClient.sendDefault("""
                🚫 <b>Acesso restrito</b>

                Este canal é exclusivo para assinantes.

                💳 <b>Assine e libere agora:</b>
                🔗 %s

                Depois do pagamento, você receberá o link automaticamente (na etapa 2).
                Enquanto isso, use /renovar para ver o link de pagamento.
                """.formatted(pagamentoUrl));
    }

    private void cmdStatus(Long chatId, Long userId) {
        var opt = assinanteRepo.findByTelegramUserId(userId);

        if (opt.isEmpty() || !opt.get().isAtivoAgora()) {
            telegramClient.sendDefault("""
                    ❌ <b>Status:</b> INATIVO

                    Para assinar/renovar:
                    🔗 %s
                    """.formatted(pagamentoUrl));
            return;
        }

        Assinante a = opt.get();
        telegramClient.sendDefault("""
                ✅ <b>Status:</b> ATIVO
                ⏳ <b>Válido até:</b> %s

                Se precisar de novo link do canal:
                use /start
                """.formatted(a.getDataFim()));
    }

    private void cmdRenovar(Long chatId, Long userId) {
        // por enquanto: só manda o link de pagamento
        telegramClient.sendDefault("""
                ♻️ <b>Renovação</b>

                Pague aqui para renovar:
                🔗 %s

                (Na etapa 2 vamos automatizar a aprovação via webhook Pix.)
                """.formatted(pagamentoUrl));
    }

    private void cmdAjuda(Long chatId) {
        telegramClient.sendDefault("""
                <b>📌 Comandos</b>
                /start - iniciar e receber link (se ativo)
                /status - ver validade
                /renovar - link de renovação
                """);
    }

    // utilitário que você vai usar na etapa 2 (quando o pagamento aprovar)
    public void ativarAssinatura(Long userId, int dias) {
        Assinante a = assinanteRepo.findByTelegramUserId(userId).orElseThrow();
        a.setAtivo(true);
        a.setDataInicio(LocalDateTime.now());
        a.setDataFim(LocalDateTime.now().plusDays(dias));
        assinanteRepo.save(a);
    }
}