package com.lidiano.licitabot.repository;

import com.lidiano.licitabot.model.Assinante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssinanteRepository extends JpaRepository<Assinante, Long> {
    Optional<Assinante> findByTelegramUserId(Long telegramUserId);
}
