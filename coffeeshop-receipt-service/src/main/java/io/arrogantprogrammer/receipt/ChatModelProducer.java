package io.arrogantprogrammer.receipt;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;

/**
 * CDI producer that creates the ChatModel bean for the Camel LangChain4j components.
 * The model connects to Docker Model Runner (OpenAI-compatible endpoint).
 * The bean is named "chatModel" so the Camel route can reference it as "#chatModel".
 */
@ApplicationScoped
public class ChatModelProducer {

    @ConfigProperty(name = "quarkus.langchain4j.openai.base-url")
    String baseUrl;

    @ConfigProperty(name = "quarkus.langchain4j.openai.chat-model.model-name")
    String modelName;

    @ConfigProperty(name = "quarkus.langchain4j.openai.api-key")
    String apiKey;

    @ConfigProperty(name = "quarkus.langchain4j.openai.chat-model.temperature")
    double temperature;

    @Produces
    @ApplicationScoped
    @Named("chatModel")
    public ChatModel chatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .modelName(modelName)
                .apiKey(apiKey)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(30))
                .build();
    }
}
