package com.lidiano.licitabot.controller;

import com.lidiano.licitabot.client.PncpClient;
import com.lidiano.licitabot.client.TelegramClient;
import com.lidiano.licitabot.dto.PncpResponseDTO;
import com.lidiano.licitabot.service.AssinaturaService;
import com.lidiano.licitabot.service.LicitacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final PncpClient pncpClient;
    private final LicitacaoService licitacaoService;
    private final TelegramClient telegramClient;
    private final AssinaturaService assinaturaService;

    public AdminController(
            PncpClient pncpClient,
            LicitacaoService licitacaoService,
            TelegramClient telegramClient,
            AssinaturaService assinaturaService
    ) {
        this.pncpClient = pncpClient;
        this.licitacaoService = licitacaoService;
        this.telegramClient = telegramClient;
        this.assinaturaService = assinaturaService;
    }

    // 1) Busca no PNCP e salva no banco AGORA
    @PostMapping("/rodar-busca")
    public ResponseEntity<String> rodarBuscaAgora() {
        PncpResponseDTO resp = pncpClient.buscarLicitacoes();
        licitacaoService.salvarNovas(resp);
        return ResponseEntity.ok("Busca executada e persistência concluída.");
    }

    // 2) Dispara o resumo diário AGORA
    @PostMapping("/enviar-resumo")
    public ResponseEntity<String> enviarResumoAgora() {
        licitacaoService.enviarResumoDiario();
        return ResponseEntity.ok("Resumo diário enviado.");
    }

    @PostMapping("/liberar")
    public String liberar(@RequestParam Long userId) {
        String link = telegramClient.createInviteLinkOneUse(3600); // 1h

        telegramClient.sendTo(userId, """
            <b>✅ Acesso liberado!</b>
            Clique para entrar no canal:
            %s
            """.formatted(link));

        return "Liberado para " + userId;
    }

    @PostMapping("/confirmar-pagamento")
    public String confirmarPagamento(@RequestParam Long userId) {
        assinaturaService.ativarOuRenovar(userId, 30); // 30 dias
        return "Pagamento confirmado e acesso liberado";
    }

}