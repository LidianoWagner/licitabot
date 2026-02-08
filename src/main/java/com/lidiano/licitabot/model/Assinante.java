package com.lidiano.licitabot.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "assinantes")
public class Assinante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long telegramUserId;
    private String username;

    private boolean ativo;

    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;

    public boolean isAtivoAgora() {
        return ativo && dataFim != null && dataFim.isAfter(LocalDateTime.now());
    }

    // getters/setters
    public Long getId() { return id; }
    public Long getTelegramUserId() { return telegramUserId; }
    public void setTelegramUserId(Long telegramUserId) { this.telegramUserId = telegramUserId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
}
