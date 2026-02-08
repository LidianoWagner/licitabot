package com.lidiano.licitabot.repository;

import com.lidiano.licitabot.model.Licitacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LicitacaoRepository
        extends JpaRepository<Licitacao, Long>, JpaSpecificationExecutor<Licitacao> {

    Optional<Licitacao> findByNumeroControlePNCP(String numeroControlePNCP);

    boolean existsByNumeroControlePNCP(String numeroControlePNCP);

    List<Licitacao> findByDataCriacaoBetweenOrderByValorEstimadoDesc(LocalDateTime ini, LocalDateTime fim);
}