package com.gajonuco.pecasbr.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limita quantas mensagens cada origem pode enviar ao agente por minuto.
 * A contagem fica em memória: vale por instância da API e zera no reinício.
 */
public class LimiteDeMensagens {

    private static final Duration JANELA = Duration.ofMinutes(1);

    private final int maximo;
    private final Clock relogio;
    private final Map<String, Janela> janelas = new ConcurrentHashMap<>();

    private record Janela(Instant inicio, int total) {}

    public LimiteDeMensagens(int maximo, Clock relogio) {
        this.maximo = maximo;
        this.relogio = relogio;
    }

    public boolean permitir(String origem) {
        Instant agora = relogio.instant();
        janelas.values().removeIf(janela -> !agora.isBefore(janela.inicio().plus(JANELA)));

        Janela atual = janelas.merge(origem, new Janela(agora, 1),
                (anterior, nova) -> new Janela(anterior.inicio(), anterior.total() + 1));

        return atual.total() <= maximo;
    }
}
