package com.lidiano.licitabot.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TelegramUpdate {
    private long update_id;
    private TelegramMessage message;
    private TelegramCallbackQuery callback_query;

    public long getUpdate_id() { return update_id; }
    public void setUpdate_id(long update_id) { this.update_id = update_id; }

    public TelegramMessage getMessage() { return message; }
    public void setMessage(TelegramMessage message) { this.message = message; }

    public TelegramCallbackQuery getCallback_query() { return callback_query; }
    public void setCallback_query(TelegramCallbackQuery callback_query) { this.callback_query = callback_query; }
}
