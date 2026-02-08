package com.lidiano.licitabot.controller;

import com.lidiano.licitabot.client.TelegramClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TelegramTestController {

    private final TelegramClient telegramClient;

    public TelegramTestController(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @GetMapping("/test-telegram")
    public String testarTelegram() {
        telegramClient.sendDefault("<b>🚀 Teste OK!</b>\nMensagem enviada pelo LicitaBot.");
        return "Mensagem enviada para o Telegram";
    }

    @GetMapping("/test-invite")
    public String testInvite() {
        String link = telegramClient.createInviteLinkOneUse(600); // 10 min
        telegramClient.sendDefault("<b>✅ Link gerado:</b>\n" + link);
        return "Invite enviado no Telegram";
    }
}
