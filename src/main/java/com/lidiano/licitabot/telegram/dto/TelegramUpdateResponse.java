package com.lidiano.licitabot.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TelegramUpdateResponse {
    private boolean ok;
    private List<TelegramUpdate> result;

    public boolean isOk() { return ok; }
    public void setOk(boolean ok) { this.ok = ok; }

    public List<TelegramUpdate> getResult() { return result; }
    public void setResult(List<TelegramUpdate> result) { this.result = result; }
}
