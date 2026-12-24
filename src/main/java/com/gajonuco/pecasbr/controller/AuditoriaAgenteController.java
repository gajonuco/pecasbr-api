package com.gajonuco.pecasbr.controller;

import com.gajonuco.pecasbr.dto.PaginaAuditoriaDTO;
import com.gajonuco.pecasbr.service.AuditoriaAgenteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** Consulta do histórico do agente. Acesso restrito a ADMIN na configuração de segurança. */
@RestController
public class AuditoriaAgenteController {

    private final AuditoriaAgenteService auditoria;

    public AuditoriaAgenteController(AuditoriaAgenteService auditoria) {
        this.auditoria = auditoria;
    }

    @GetMapping("/agente/auditoria")
    public PaginaAuditoriaDTO consultar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(required = false) String sessao,
            @RequestParam(required = false) String cliente,
            @RequestParam(defaultValue = "0") int pagina) {
        return auditoria.consultar(de, ate, sessao, cliente, pagina);
    }
}
