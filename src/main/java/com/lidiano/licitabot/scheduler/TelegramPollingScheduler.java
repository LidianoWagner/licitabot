package com.lidiano.licitabot.scheduler;

import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.service.AssinaturaService;
import com.lidiano.licitabot.telegram.dto.TelegramCallbackQuery;
import com.lidiano.licitabot.telegram.dto.TelegramMessage;
import com.lidiano.licitabot.telegram.dto.TelegramUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TelegramPollingScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(TelegramPollingScheduler.class);

    private final TelegramClient telegramClient;
    private final AssinaturaService assinaturaService;

    private long offset = 0;

    public TelegramPollingScheduler(
            TelegramClient telegramClient,
            AssinaturaService assinaturaService
    ) {
        this.telegramClient = telegramClient;
        this.assinaturaService = assinaturaService;
    }

    @Scheduled(fixedDelay = 2000) // a cada 2 segundos
    public void poll() {

        var resp = telegramClient.getUpdates(offset, 10);
        if (resp == null || !resp.isOk() || resp.getResult() == null) {
            return;
        }

        for (TelegramUpdate upd : resp.getResult()) {
            offset = upd.getUpdate_id() + 1;

            if (upd.getMessage() != null) {
                tratarMensagem(upd.getMessage());
            } else if (upd.getCallback_query() != null) {
                tratarCallback(upd.getCallback_query());
            }
        }
    }

    private void tratarMensagem(TelegramMessage msg) {
        String text = msg.getText();
        if (text == null) return;

        String chatId = String.valueOf(msg.getChat().getId());

        if (text.startsWith("/start")) {

            String html = """
                    <b>👋 Bem-vindo ao LicitaBot</b>

                    Escolha uma opção:
                    """;

            telegramClient.sendButtons(chatId, html, new String[][]{
                    {"💳 Assinar mensal", "MENU_ASSINAR"},
                    {"📊 Ver exemplos", "MENU_EXEMPLOS"},
                    {"📌 Status da assinatura", "MENU_STATUS"},
                    {"🆘 Suporte", "MENU_SUPORTE"}
            });
            return;
        }

        // fallback
        telegramClient.sendTo(chatId,
                "Use /start para abrir o menu.");
    }

    private void tratarCallback(TelegramCallbackQuery cb) {

        String data = cb.getData();
        String callbackId = cb.getId();
        String chatId = String.valueOf(cb.getMessage().getChat().getId());
        Long userId = cb.getFrom().getId();

        try {
            switch (data) {

                case "MENU_ASSINAR" -> {
                    telegramClient.sendTo(chatId, """
                        <b>💳 Assinatura LicitaBot</b>

                        📅 Plano mensal: <b>R$ 29,90</b>

                        🔓 Acesso ao canal premium com licitações filtradas
                        🚀 Atualizações automáticas
                        📊 Resumo diário

                        👉 Após o pagamento, o acesso é liberado automaticamente.
                        """);
                }

                case "MENU_STATUS" -> {
                    boolean ativa = assinaturaService.isAtiva(userId);

                    if (ativa) {
                        telegramClient.sendTo(chatId,
                                "<b>✅ Assinatura ativa</b>\n" +
                                        "Você tem acesso ao canal premium.");
                    } else {
                        telegramClient.sendTo(chatId,
                                "<b>⛔ Assinatura inativa</b>\n" +
                                        "Clique em <b>Assinar mensal</b> para liberar o acesso.");
                    }
                }

                case "MENU_EXEMPLOS" -> {
                    telegramClient.sendTo(chatId, """
                        <b>📊 Exemplos de licitações</b>

                        • Obras de pavimentação – R$ 2.300.000
                        • Reforma escolar – R$ 850.000
                        • Manutenção predial – R$ 420.000

                        👉 No canal premium você recebe tudo filtrado.
                        """);
                }

                case "MENU_SUPORTE" -> {
                    telegramClient.sendTo(chatId,
                            "<b>🆘 Suporte</b>\n\n" +
                                    "Entre em contato: @SEU_USUARIO");
                }

                default -> {
                    telegramClient.sendTo(chatId, "Opção inválida.");
                }
            }
        } catch (Exception e) {
            log.error("Erro ao tratar callback {}", data, e);
        } finally {
            telegramClient.answerCallback(callbackId);
        }
    }
}