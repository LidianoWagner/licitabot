package com.lidiano.licitabot.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lidiano.licitabot.telegram.dto.TelegramUpdateResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Component
public class TelegramClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${telegram.bot-token}")
    private String botToken;

    @Value("${telegram.chat-id}")
    private String defaultChatId;

    @Value("${telegram.canal-pago-chat-id}")
    private String paidChatId;

    public TelegramClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    private String api(String path) {
        return "https://api.telegram.org/bot" + botToken + "/" + path;
    }

    // ---------- envio básico ----------
    public void sendDefault(String html) {
        sendTo(defaultChatId, html);
    }

    public void sendPaid(String html) {
        sendTo(paidChatId, html);
    }

    public void sendTo(String chatId, String html) {
        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("text", html);
        body.put("parse_mode", "HTML");
        postJson(api("sendMessage"), body);
    }

    public void sendTo(Long chatId, String html) {
        sendTo(String.valueOf(chatId), html);
    }

    // ---------- botões ----------
    public void sendButtons(String chatId, String html, String[][] buttons) {
        // buttons: { {"Texto", "CALLBACK_DATA"}, ... }
        Map<String, Object> replyMarkup = new HashMap<>();
        List<List<Map<String, String>>> inlineKeyboard = new ArrayList<>();

        for (String[] b : buttons) {
            Map<String, String> btn = new HashMap<>();
            btn.put("text", b[0]);
            btn.put("callback_data", b[1]);
            inlineKeyboard.add(List.of(btn));
        }

        replyMarkup.put("inline_keyboard", inlineKeyboard);

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("text", html);
        body.put("parse_mode", "HTML");
        body.put("reply_markup", replyMarkup);

        postJson(api("sendMessage"), body);
    }

    public void answerCallback(String callbackQueryId) {
        Map<String, Object> body = new HashMap<>();
        body.put("callback_query_id", callbackQueryId);
        postJson(api("answerCallbackQuery"), body);
    }

    // ---------- invite link 1 uso ----------
    public String createInviteLinkOneUse(int expiraEmSegundos) {
        long expireDateUnix = (System.currentTimeMillis() / 1000L) + expiraEmSegundos;

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", paidChatId);
        body.put("member_limit", 1);
        body.put("expire_date", expireDateUnix);

        Map<String, Object> resp = postJsonForMap(api("createChatInviteLink"), body);

        Object ok = resp.get("ok");
        if (!Boolean.TRUE.equals(ok)) {
            throw new RuntimeException("Falha ao criar invite link: " + resp);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) resp.get("result");
        return (String) result.get("invite_link");
    }

    // ---------- remover do canal pago ----------
    public void kickFromPaid(Long userId) {
        // ban
        Map<String, Object> ban = new HashMap<>();
        ban.put("chat_id", paidChatId);
        ban.put("user_id", userId);
        ban.put("revoke_messages", true);
        postJson(api("banChatMember"), ban);

        // unban (para permitir voltar quando pagar)
        Map<String, Object> unban = new HashMap<>();
        unban.put("chat_id", paidChatId);
        unban.put("user_id", userId);
        postJson(api("unbanChatMember"), unban);
    }

    // ---------- getUpdates ----------
    public TelegramUpdateResponse getUpdates(long offset, int timeoutSeconds) {
        String url = UriComponentsBuilder
                .fromUriString(api("getUpdates"))
                .queryParam("offset", offset)
                .queryParam("timeout", timeoutSeconds)
                .build()
                .toUriString();

        String json = restTemplate.getForObject(url, String.class);
        try {
            return objectMapper.readValue(json, TelegramUpdateResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao ler getUpdates do Telegram", e);
        }
    }

    // ---------- helpers ----------
    private void postJson(String url, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> postJsonForMap(String url, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
        return (Map<String, Object>) resp.getBody();
    }
}
