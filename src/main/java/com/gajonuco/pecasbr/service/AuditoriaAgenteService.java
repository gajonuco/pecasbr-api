package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dao.AuditoriaAgenteDAO;
import com.gajonuco.pecasbr.dto.AgenteMensagemRequest;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.dto.PaginaAuditoriaDTO;
import com.gajonuco.pecasbr.model.AuditoriaAgente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditoriaAgenteService {

    static final int TAMANHO_PAGINA = 20;
    private static final int LIMITE_TEXTO = 10_000;
    private static final Logger log = LoggerFactory.getLogger(AuditoriaAgenteService.class);

    private final AuditoriaAgenteDAO dao;
    private final int retencaoDias;
    private final String modelo;

    public AuditoriaAgenteService(
            AuditoriaAgenteDAO dao,
            @Value("${agente.auditoria.retencao-dias:90}") int retencaoDias,
            @Value("${gemini.model-name}") String modelo) {
        this.dao = dao;
        this.retencaoDias = retencaoDias;
        this.modelo = modelo;
    }

    /** Nunca interrompe o atendimento: se a gravação falhar, só registra o aviso. */
    public void registrar(AgenteMensagemRequest request, String cliente,
                          AgenteMensagemResponse resposta, Exception erro, long duracaoMs) {
        try {
            String resultados = request.resultados().stream()
                    .map(r -> r.tipo() + " | sucesso: " + r.sucesso() + " | " + r.detalhe())
                    .collect(Collectors.joining("\n"));
            List<?> acoes = resposta == null || resposta.acoesSugeridas() == null
                    ? List.of()
                    : resposta.acoesSugeridas();

            dao.save(new AuditoriaAgente(
                    LocalDateTime.now(),
                    cortar(request.sessionId(), 100),
                    cortar(cliente, 255),
                    proteger(request.mensagem()),
                    proteger(resultados),
                    proteger(resposta == null ? null : resposta.resposta()),
                    proteger(acoes.stream().map(String::valueOf).collect(Collectors.joining("\n"))),
                    erro == null ? null : cortar(erro.getClass().getSimpleName(), 100),
                    cortar(modelo, 100),
                    duracaoMs));
        } catch (RuntimeException e) {
            // Só o tipo: a mensagem de um erro de banco pode repetir o conteúdo da conversa.
            log.warn("Falha ao gravar a auditoria do agente: {}", e.getClass().getSimpleName());
        }
    }

    public PaginaAuditoriaDTO consultar(LocalDate de, LocalDate ate, String sessionId,
                                        String cliente, int pagina) {
        LocalDate fim = ate == null ? LocalDate.now() : ate;
        LocalDate inicio = de == null ? fim.minusDays(retencaoDias) : de;

        Page<AuditoriaAgente> encontrados = dao.filtrar(
                inicio.atStartOfDay(),
                fim.plusDays(1).atStartOfDay(),
                vazioParaNulo(sessionId),
                vazioParaNulo(cliente),
                PageRequest.of(Math.max(0, pagina), TAMANHO_PAGINA));

        return new PaginaAuditoriaDTO(encontrados.getContent(), encontrados.getTotalElements(),
                encontrados.getNumber(), TAMANHO_PAGINA);
    }

    /** Roda pouco depois de a aplicação subir e depois uma vez por dia. */
    @Scheduled(initialDelay = 60_000, fixedDelay = 86_400_000)
    @Transactional
    public void apagarExpirados() {
        dao.apagarAnterioresA(LocalDateTime.now().minusDays(retencaoDias));
    }

    private static String proteger(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return cortar(MascaradorDeDadosPessoais.mascarar(texto), LIMITE_TEXTO);
    }

    private static String cortar(String texto, int limite) {
        return texto == null || texto.length() <= limite ? texto : texto.substring(0, limite);
    }

    private static String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
