package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dto.AcaoSugerida;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Ações que as ferramentas registraram durante a requisição atual, na ordem das chamadas. */
@Component
public class AcaoSugeridaHolder {

    private final ThreadLocal<List<AcaoSugerida>> acoes = ThreadLocal.withInitial(ArrayList::new);

    public void definir(AcaoSugerida acao) {
        // Uma chamada de ferramenta idêntica repetida não pode duplicar a operação.
        if (!acoes.get().contains(acao)) {
            acoes.get().add(acao);
        }
    }

    public List<AcaoSugerida> consumir() {
        List<AcaoSugerida> registradas = List.copyOf(acoes.get());
        acoes.remove();
        return registradas;
    }
}
