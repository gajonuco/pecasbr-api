package com.gajonuco.pecasbr.config;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;

import java.util.ArrayList;
import java.util.List;

/**
 * Memória de conversa que descarta turnos inteiros (a mensagem do usuário e tudo o que veio
 * em resposta a ela). Cortar mensagem a mensagem pode deixar o histórico começando em uma
 * chamada de ferramenta, e o Gemini recusa esse histórico com erro 400.
 *
 * <p>O turno em andamento nunca é descartado, mesmo que ultrapasse o limite.
 */
class MemoriaPorTurnos implements ChatMemory {

    private final Object id;
    private final int maximoDeMensagens;
    private final List<ChatMessage> mensagens = new ArrayList<>();

    MemoriaPorTurnos(Object id, int maximoDeMensagens) {
        this.id = id;
        this.maximoDeMensagens = maximoDeMensagens;
    }

    @Override
    public Object id() {
        return id;
    }

    @Override
    public synchronized void add(ChatMessage mensagem) {
        if (mensagem instanceof SystemMessage) {
            mensagens.removeIf(SystemMessage.class::isInstance);
            mensagens.add(0, mensagem);
        } else {
            mensagens.add(mensagem);
        }
        descartarTurnosAntigos();
    }

    @Override
    public synchronized List<ChatMessage> messages() {
        return new ArrayList<>(mensagens);
    }

    @Override
    public synchronized void clear() {
        mensagens.clear();
    }

    private void descartarTurnosAntigos() {
        while (mensagens.size() > maximoDeMensagens) {
            int inicio = mensagens.get(0) instanceof SystemMessage ? 1 : 0;
            int proximoTurno = indiceDoProximoUsuario(inicio + 1);
            if (proximoTurno < 0) {
                return;
            }
            mensagens.subList(inicio, proximoTurno).clear();
        }
    }

    private int indiceDoProximoUsuario(int aPartirDe) {
        for (int i = aPartirDe; i < mensagens.size(); i++) {
            if (mensagens.get(i) instanceof UserMessage) {
                return i;
            }
        }
        return -1;
    }
}
