package com.gajonuco.pecasbr.service;

import java.util.regex.Pattern;

/**
 * Oculta, antes de gravar, os dados pessoais que têm formato reconhecível.
 * Não identifica nomes nem endereços escritos livremente.
 */
public final class MascaradorDeDadosPessoais {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");

    private static final Pattern CARTAO = Pattern.compile(
            "(?<!\\d)(\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{1,7}|\\d{4}[ -]?\\d{6}[ -]?\\d{4,5})(?!\\d)");

    private static final Pattern CPF = Pattern.compile(
            "(?<!\\d)\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}(?!\\d)");

    private static final Pattern TELEFONE = Pattern.compile(
            "(?<!\\d)(\\+?55[ .-]?)?(\\(\\d{2}\\)|\\d{2})[ .-]?(9[ .-]?)?\\d{4}[ .-]?\\d{4}(?!\\d)");

    private MascaradorDeDadosPessoais() {
    }

    public static String mascarar(String texto) {
        if (texto == null) {
            return null;
        }
        String mascarado = EMAIL.matcher(texto).replaceAll("[e-mail]");
        mascarado = CARTAO.matcher(mascarado).replaceAll("[cartão]");
        mascarado = CPF.matcher(mascarado).replaceAll("[CPF]");
        return TELEFONE.matcher(mascarado).replaceAll("[telefone]");
    }
}
