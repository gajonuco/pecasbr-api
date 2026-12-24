package com.gajonuco.pecasbr.dto;

import com.gajonuco.pecasbr.model.AuditoriaAgente;

import java.util.List;

public record PaginaAuditoriaDTO(List<AuditoriaAgente> itens, long total, int pagina, int tamanho) {}
