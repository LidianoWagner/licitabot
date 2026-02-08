package com.lidiano.licitabot.repository.spec;

import com.lidiano.licitabot.model.Licitacao;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LicitacaoSpecifications {

    // =========================
    // UF IN (SP, MG, RJ...)
    // =========================
    public static Specification<Licitacao> ufEm(List<String> ufs) {
        return (root, query, cb) -> root.get("uf").in(ufs);
    }

    // =========================
    // VALOR MÍNIMO
    // =========================
    public static Specification<Licitacao> valorMin(BigDecimal valorMin) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("valorEstimado"), valorMin);
    }

    // =========================
    // TEXTO CONTÉM (OR)
    // exemplo: "obra|reforma|asfalto"
    // =========================
    public static Specification<Licitacao> textoContemQualquer(String textoPipe) {

        String[] termos = textoPipe.split("\\|");

        return (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();

            for (String t : termos) {
                if (t == null || t.isBlank()) continue;

                String like = "%" + t.trim().toLowerCase() + "%";

                preds.add(cb.like(cb.lower(root.get("orgao")), like));
                preds.add(cb.like(cb.lower(root.get("modalidade")), like));
                preds.add(cb.like(cb.lower(root.get("municipio")), like));

                // Se existir no modelo:
                // preds.add(cb.like(cb.lower(root.get("objeto")), like));
            }

            if (preds.isEmpty()) {
                return cb.conjunction(); // sem filtro
            }

            return cb.or(preds.toArray(new Predicate[0]));
        };
    }

    // =========================
    // DATA DE CRIAÇÃO ENTRE
    // =========================
    public static Specification<Licitacao> criadoEntre(LocalDateTime ini, LocalDateTime fim) {
        return (root, query, cb) ->
                cb.between(root.get("dataCriacao"), ini, fim);
    }

    public static Specification<Licitacao> ufIgual(String uf) {
        return (root, query, cb) -> cb.equal(root.get("uf"), uf);
    }

    public static Specification<Licitacao> textoContem(String texto) {
        // reusa a lógica do "pipe", só que com 1 termo
        return textoContemQualquer(texto);
    }

}
