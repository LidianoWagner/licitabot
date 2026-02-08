package com.lidiano.licitabot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "resumo")
public class ResumoDiarioProperties {

    private Integer hora = 18;
    private Integer minuto = 0;

    private List<String> uf = new ArrayList<>(); // <- agora lista
    private BigDecimal valorMin;
    private String texto;

    private Integer limite = 20;

    public Integer getHora() { return hora; }
    public void setHora(Integer hora) { this.hora = hora; }

    public Integer getMinuto() { return minuto; }
    public void setMinuto(Integer minuto) { this.minuto = minuto; }

    public List<String> getUf() { return uf; }
    public void setUf(List<String> uf) { this.uf = uf; }

    public BigDecimal getValorMin() { return valorMin; }
    public void setValorMin(BigDecimal valorMin) { this.valorMin = valorMin; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public Integer getLimite() { return limite; }
    public void setLimite(Integer limite) { this.limite = limite; }
}