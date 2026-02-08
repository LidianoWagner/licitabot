package com.lidiano.licitabot.repository;

import com.lidiano.licitabot.model.Assinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AssinaturaRepository extends JpaRepository<Assinatura, Long> {

    Optional<Assinatura> findByUserId(Long userId);

    List<Assinatura> findByAtivaTrueAndVencimentoBefore(LocalDateTime agora);
}
