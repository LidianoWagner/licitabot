package com.lidiano.licitabot.service;

import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.config.ResumoDiarioProperties;
import com.lidiano.licitabot.dto.LicitacaoDTO;
import com.lidiano.licitabot.dto.PncpResponseDTO;
import com.lidiano.licitabot.model.Licitacao;
import com.lidiano.licitabot.repository.LicitacaoRepository;
import com.lidiano.licitabot.repository.spec.LicitacaoSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LicitacaoService {

    private static final Logger log = LoggerFactory.getLogger(LicitacaoService.class);

    private final LicitacaoRepository repository;
    private final TelegramClient telegramClient;
    private final ResumoDiarioProperties resumoProps;

    public LicitacaoService(
            LicitacaoRepository repository,
            TelegramClient telegramClient,
            ResumoDiarioProperties resumoProps
    ) {
        this.repository = repository;
        this.telegramClient = telegramClient;
        this.resumoProps = resumoProps;
    }

    // ============================
    // SALVAR NOVAS (scheduler)
    // ============================
    public void salvarNovas(PncpResponseDTO response) {

        AtomicInteger novas = new AtomicInteger();
        AtomicInteger duplicadas = new AtomicInteger();

        StringBuilder msg = new StringBuilder("<b>🚨 Novas licitações (agora)</b>\n\n");

        response.getData().forEach(dto -> {
            if (repository.existsByNumeroControlePNCP(dto.getNumeroControlePNCP())) {
                duplicadas.incrementAndGet();
                return;
            }

            Licitacao salva = repository.save(mapear(dto));
            novas.incrementAndGet();

            msg.append(formatarResumo(salva)).append("\n\n");
        });

        if (novas.get() > 0) {
            enviarEmPartesTelegram(msg.toString(), 3800);
        }

        log.info("Licitações novas: {} | Duplicadas: {}", novas.get(), duplicadas.get());
    }

    // ============================
    // LISTAR (controller simples)
    // ============================
    public List<Licitacao> listarTodas() {
        return repository.findAll();
    }

    public Licitacao salvar(Licitacao licitacao) {
        return repository.save(licitacao);
    }

    // ============================
    // FILTROS (endpoint paginado)
    // ============================
    public Page<Licitacao> buscarComFiltros(String uf, BigDecimal valorMin, String texto, int page, int size) {

        var pageable = PageRequest.of(page, size);
        Specification<Licitacao> spec = (root, query, cb) -> cb.conjunction(); // sempre TRUE

        if (uf != null && !uf.isBlank()) {
            spec = spec.and(LicitacaoSpecifications.ufIgual(uf));
        }

        if (valorMin != null) {
            spec = spec.and(LicitacaoSpecifications.valorMin(valorMin));
        }

        if (texto != null && !texto.isBlank()) {
            spec = spec.and(LicitacaoSpecifications.textoContem(texto));
        }

        return repository.findAll(spec, pageable);
    }

    // ============================
    // RESUMO DIÁRIO (com filtros)
    // ============================
    public void enviarResumoDiario() {

        LocalDate hoje = LocalDate.now();
        LocalDateTime ini = hoje.atStartOfDay();
        LocalDateTime fim = hoje.plusDays(1).atStartOfDay().minusNanos(1);

        Specification<Licitacao> spec = (root, query, cb) -> cb.conjunction();
        spec = spec.and(LicitacaoSpecifications.criadoEntre(ini, fim));

        // Filtros do properties
        if (resumoProps.getUf() != null && !resumoProps.getUf().isEmpty()) {
            spec = spec.and(LicitacaoSpecifications.ufEm(resumoProps.getUf()));
        }

        if (resumoProps.getValorMin() != null) {
            spec = spec.and(LicitacaoSpecifications.valorMin(resumoProps.getValorMin()));
        }

        if (resumoProps.getTexto() != null && !resumoProps.getTexto().isBlank()) {
            spec = spec.and(LicitacaoSpecifications.textoContemQualquer(resumoProps.getTexto()));
        }

        // Ordena por maior valor
        List<Licitacao> lista = repository.findAll(spec, Sort.by(Sort.Direction.DESC, "valorEstimado"));

        String ufTxt = (resumoProps.getUf() == null || resumoProps.getUf().isEmpty())
                ? "TODAS"
                : String.join(",", resumoProps.getUf());

        String minTxt = (resumoProps.getValorMin() == null)
                ? "N/A"
                : "R$ " + resumoProps.getValorMin();

        String textoTxt = (resumoProps.getTexto() == null || resumoProps.getTexto().isBlank())
                ? "N/A"
                : resumoProps.getTexto();

        if (lista.isEmpty()) {
            telegramClient.sendDefault(
                    "<b>📌 Resumo do dia</b>\n\n" +
                            "<b>Filtros:</b> UF=" + ufTxt + " | Min=" + minTxt + " | Texto=" + textoTxt + "\n\n" +
                            "Nenhuma licitação nova hoje (nos filtros atuais)."
            );
            return;
        }

        int limitePadrao = 20;
        int limite = Math.min(resumoProps.getLimite() == null ? limitePadrao : resumoProps.getLimite(), lista.size());

        StringBuilder msg = new StringBuilder("<b>📌 Resumo do dia</b>\n\n");
        msg.append("<b>Total:</b> ").append(lista.size()).append("\n");
        msg.append("<b>Filtros:</b> UF=").append(ufTxt)
                .append(" | Min=").append(minTxt)
                .append(" | Texto=").append(textoTxt)
                .append("\n\n");

        for (int i = 0; i < limite; i++) {
            msg.append(formatarResumo(lista.get(i))).append("\n\n");
        }

        if (lista.size() > limite) {
            msg.append("… e mais ").append(lista.size() - limite).append(" licitações.\n");
        }

        enviarEmPartesTelegram(msg.toString(), 3800);
    }

    // ============================
    // MAPEAMENTO
    // ============================
    private Licitacao mapear(LicitacaoDTO dto) {

        Licitacao l = new Licitacao();

        l.setNumeroControlePNCP(dto.getNumeroControlePNCP());
        l.setModalidade(dto.getModalidadeNome());
        l.setOrgao(dto.getUnidadeOrgao().getNomeUnidade());
        l.setMunicipio(dto.getUnidadeOrgao().getMunicipioNome());
        l.setUf(dto.getUnidadeOrgao().getUfSigla());
        l.setValorEstimado(dto.getValorTotalEstimado());
        l.setDataPublicacao(dto.getDataPublicacaoPncp().toLocalDate());
        l.setDataCriacao(LocalDateTime.now());

        return l;
    }

    // ============================
    // FORMATADORES
    // ============================
    @SuppressWarnings("unused")
    private String formatarMensagem(Licitacao l) {
        return """
        <b>🚨 Nova Licitação</b>
        <b>UF:</b> %s
        <b>Município:</b> %s
        <b>Órgão:</b> %s
        <b>Modalidade:</b> %s
        <b>Valor estimado:</b> R$ %s
        <b>Publicação:</b> %s
        <b>PNCP:</b> <a href="https://pncp.gov.br/app/editais/%s">Abrir licitação</a>
        """.formatted(
                l.getUf(),
                l.getMunicipio(),
                l.getOrgao(),
                l.getModalidade(),
                l.getValorEstimado(),
                l.getDataPublicacao(),
                l.getNumeroControlePNCP()
        );
    }

    private String formatarResumo(Licitacao l) {
        return """
• <b>%s</b> – %s/%s
  💰 R$ %s
  🔗 <a href="https://pncp.gov.br/app/editais/%s">Abrir</a>
""".formatted(
                l.getOrgao(),
                l.getMunicipio(),
                l.getUf(),
                l.getValorEstimado(),
                l.getNumeroControlePNCP()
        );
    }

    // ============================
    // TELEGRAM: enviar em partes (sem quebrar HTML)
    // ============================
    private void enviarEmPartesTelegram(String texto, int max) {
        String[] linhas = texto.split("\n");
        StringBuilder bloco = new StringBuilder();

        for (String linha : linhas) {
            if (bloco.length() + linha.length() + 1 > max) {
                telegramClient.sendDefault(bloco.toString());
                bloco.setLength(0);
            }
            bloco.append(linha).append("\n");
        }

        if (!bloco.isEmpty()) {
            telegramClient.sendDefault(bloco.toString());
        }
    }
}
