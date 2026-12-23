package com.gajonuco.pecasbr.config;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GeminiConfigChatMemoryTest {

    private final GeminiConfig geminiConfig = new GeminiConfig();

    @Test
    void devePreservarMensagensDentroDaMesmaSessao() {
        ChatMemoryProvider provider = geminiConfig.chatMemoryProvider();
        ChatMemory memoria = provider.get("sessao-A");

        memoria.add(UserMessage.from("Meu nome é Gabriel"));

        assertThat(memoria.messages()).hasSize(1);
    }

    @Test
    void naoDeveCompartilharMemoriaEntreSessoesDiferentes() {
        ChatMemoryProvider provider = geminiConfig.chatMemoryProvider();

        ChatMemory memoriaA = provider.get("sessao-A");
        memoriaA.add(UserMessage.from("Meu nome é Gabriel"));

        ChatMemory memoriaB = provider.get("sessao-B");

        assertThat(memoriaB.messages()).isEmpty();
    }

    @Test
    void naoDeveComecarHistoricoComChamadaDeFerramenta() {
        ChatMemory memoria = geminiConfig.chatMemoryProvider().get("sessao-A");
        ToolExecutionRequest chamada = ToolExecutionRequest.builder()
                .id("1").name("consultarProdutosPorNome").arguments("{}").build();
        memoria.add(SystemMessage.from("instruções"));

        for (int turno = 0; turno < 30; turno++) {
            memoria.add(UserMessage.from("pedido " + turno));
            memoria.add(AiMessage.from(chamada));
            memoria.add(ToolExecutionResultMessage.from(chamada, "[]"));
            memoria.add(AiMessage.from("resposta " + turno));

            List<ChatMessage> mensagens = memoria.messages();
            assertThat(mensagens.size()).isLessThanOrEqualTo(20);
            assertThat(mensagens.get(0)).isInstanceOf(SystemMessage.class);
            assertThat(mensagens.get(1)).isInstanceOf(UserMessage.class);
        }
    }
}
