package com.gajonuco.pecasbr.service;

import org.junit.jupiter.api.Test;

import static com.gajonuco.pecasbr.service.MascaradorDeDadosPessoais.mascarar;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MascaradorDeDadosPessoaisTest {

    @Test
    void deveMascararEmailCpfTelefoneECartao() {
        assertEquals("meu e-mail é [e-mail]", mascarar("meu e-mail é ana.souza@exemplo.com.br"));
        assertEquals("CPF [CPF]", mascarar("CPF 123.456.789-09"));
        assertEquals("ligue [telefone]", mascarar("ligue (11) 98765-4321"));
        assertEquals("ou [telefone]", mascarar("ou +55 11 98765-4321"));
        assertEquals("cartão [cartão]", mascarar("cartão 4111 1111 1111 1111"));
    }

    @Test
    void naoDeveAlterarQuantidadesPrecosETamanhos() {
        String texto = "quero 2 calças tamanho 40 de R$ 1.299,90, produto 1234";
        assertEquals(texto, mascarar(texto));
    }
}
