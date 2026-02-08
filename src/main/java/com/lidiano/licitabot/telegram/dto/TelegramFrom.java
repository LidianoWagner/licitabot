package com.lidiano.licitabot.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TelegramFrom {
    public Long id;
    public String username;
    public String first_name;
}