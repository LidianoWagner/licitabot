package com.lidiano.licitabot.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TelegramCallbackQuery {
    private String id;
    private TelegramUser from;
    private TelegramMessage message;
    private String data;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TelegramUser getFrom() { return from; }
    public void setFrom(TelegramUser from) { this.from = from; }

    public TelegramMessage getMessage() { return message; }
    public void setMessage(TelegramMessage message) { this.message = message; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
}
