package com.gajonuco.pecasbr.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LimiteDeMensagensTest {

    private Instant agora = Instant.parse("2026-01-01T12:00:00Z");

    private final Clock relogio = new Clock() {
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zona) { return this; }
        @Override public Instant instant() { return agora; }
    };

    private final LimiteDeMensagens limite = new LimiteDeMensagens(2, relogio);

    @Test
    void deveBloquearAcimaDoLimiteSemAfetarOutraOrigem() {
        assertThat(limite.permitir("a")).isTrue();
        assertThat(limite.permitir("a")).isTrue();
        assertThat(limite.permitir("a")).isFalse();
        assertThat(limite.permitir("b")).isTrue();
    }

    @Test
    void deveLiberarDepoisDeUmMinuto() {
        limite.permitir("a");
        limite.permitir("a");

        agora = agora.plusSeconds(60);

        assertThat(limite.permitir("a")).isTrue();
    }
}
