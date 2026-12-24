package com.gajonuco.pecasbr.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Uma interação com o agente de IA, com dados pessoais já mascarados. */
@Entity
@Table(name = "tbl_auditoria_agente")
public class AuditoriaAgente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "session_id", nullable = false, length = 100)
    private String sessionId;

    @Column(length = 255)
    private String cliente;

    @Column(columnDefinition = "TEXT")
    private String mensagem;

    @Column(columnDefinition = "TEXT")
    private String resultados;

    @Column(columnDefinition = "TEXT")
    private String resposta;

    @Column(columnDefinition = "TEXT")
    private String acoes;

    @Column(length = 100)
    private String erro;

    @Column(length = 100)
    private String modelo;

    @Column(name = "duracao_ms", nullable = false)
    private long duracaoMs;

    protected AuditoriaAgente() {
    }

    public AuditoriaAgente(LocalDateTime criadoEm, String sessionId, String cliente, String mensagem,
                           String resultados, String resposta, String acoes, String erro,
                           String modelo, long duracaoMs) {
        this.criadoEm = criadoEm;
        this.sessionId = sessionId;
        this.cliente = cliente;
        this.mensagem = mensagem;
        this.resultados = resultados;
        this.resposta = resposta;
        this.acoes = acoes;
        this.erro = erro;
        this.modelo = modelo;
        this.duracaoMs = duracaoMs;
    }

    public Long getId() { return id; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public String getSessionId() { return sessionId; }
    public String getCliente() { return cliente; }
    public String getMensagem() { return mensagem; }
    public String getResultados() { return resultados; }
    public String getResposta() { return resposta; }
    public String getAcoes() { return acoes; }
    public String getErro() { return erro; }
    public String getModelo() { return modelo; }
    public long getDuracaoMs() { return duracaoMs; }
}
