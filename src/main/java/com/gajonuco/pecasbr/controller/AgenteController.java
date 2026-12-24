package com.gajonuco.pecasbr.controller;

import com.gajonuco.pecasbr.dto.AgenteMensagemRequest;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.security.LimiteDeMensagens;
import com.gajonuco.pecasbr.service.AgenteService;
import com.gajonuco.pecasbr.service.AuditoriaAgenteService;
import dev.langchain4j.exception.RateLimitException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;

@RestController
@RequestMapping("/agente")
public class AgenteController {

    private static final Logger log = LoggerFactory.getLogger(AgenteController.class);

    private final AgenteService agenteService;

    private final LimiteDeMensagens limite;

    private final AuditoriaAgenteService auditoria;

    public AgenteController(
            AgenteService agenteService,
            AuditoriaAgenteService auditoria,
            @Value("${agente.limite-mensagens-por-minuto:20}") int mensagensPorMinuto) {
        this.agenteService = agenteService;
        this.auditoria = auditoria;
        this.limite = new LimiteDeMensagens(mensagensPorMinuto, Clock.systemUTC());
    }

    @PostMapping("/mensagem")
    public ResponseEntity<?> conversar(
            @Valid @RequestBody AgenteMensagemRequest request,
            HttpServletRequest http,
            Authentication autenticacao) {
        // Por IP, e não por sessionId, que o cliente pode trocar a cada chamada.
        if (!limite.permitir(http.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Muitas mensagens em pouco tempo. Aguarde um minuto e tente novamente.");
        }
        long inicio = System.nanoTime();
        AgenteMensagemResponse resposta = null;
        Exception falha = null;
        try {
            resposta = agenteService.responder(
                    request.sessionId(), request.mensagem(), request.resultados());
            return ResponseEntity.ok(resposta);
        } catch (RateLimitException e) {
            falha = e;
            log.warn("Limite de requisições do Gemini atingido");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("O assistente está sobrecarregado no momento. Tente novamente em instantes.");
        } catch (Exception e) {
            falha = e;
            log.error("Erro ao chamar o agente de IA", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Não foi possível processar sua mensagem agora. Tente novamente.");
        } finally {
            auditoria.registrar(request, clienteLogado(autenticacao), resposta, falha,
                    (System.nanoTime() - inicio) / 1_000_000);
        }
    }

    /** E-mail do cliente autenticado; nulo para visitante ou usuário da equipe. */
    private static String clienteLogado(Authentication autenticacao) {
        boolean cliente = autenticacao != null && autenticacao.getAuthorities().stream()
                .anyMatch(papel -> "ROLE_CLIENTE".equals(papel.getAuthority()));
        return cliente ? autenticacao.getName() : null;
    }
}
