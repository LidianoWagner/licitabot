package com.lidiano.licitabot.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lidiano.licitabot.dto.PncpResponseDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class PncpClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    public PncpClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public PncpResponseDTO buscarLicitacoes() {
        return tentar(2, this::executarChamada);
    }

    private PncpResponseDTO executarChamada() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate inicio = hoje.minusDays(7);

            String dataInicial = inicio.format(FORMATTER);
            String dataFinal = hoje.format(FORMATTER);

            String url = String.format(
                    "https://pncp.gov.br/api/consulta/v1/contratacoes/publicacao" +
                            "?dataInicial=%s" +
                            "&dataFinal=%s" +
                            "&codigoModalidadeContratacao=1" +
                            "&pagina=1" +
                            "&tamanhoPagina=10",
                    dataInicial,
                    dataFinal
            );

            String json = restTemplate.getForObject(url, String.class);
            return objectMapper.readValue(json, PncpResponseDTO.class);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao consultar PNCP", e);
        }
    }

    private <T> T tentar(int tentativas, java.util.function.Supplier<T> acao) {
        RuntimeException ultima = null;

        for (int i = 1; i <= tentativas; i++) {
            try {
                return acao.get();
            } catch (RuntimeException e) {
                ultima = e;
                try {
                    Thread.sleep(1000L * i); // backoff simples
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
        throw ultima;
    }
}