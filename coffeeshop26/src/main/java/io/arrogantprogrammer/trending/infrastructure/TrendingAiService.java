package io.arrogantprogrammer.trending.infrastructure;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

/**
 * AI service interface for generating trending summaries using the Quarkus Langchain4j extension.
 * Calls a Docker-hosted local LLM with an OpenAI-compatible endpoint to produce
 * natural language trending summaries from aggregated order data.
 */
@RegisterAiService
public interface TrendingAiService {

    @SystemMessage("""
            You are a friendly coffeeshop assistant. Your job is to write short, engaging trending summaries
            that highlight what customers are ordering right now. Keep your response to one or two sentences.
            Be warm, enthusiastic, and make the items sound appealing. Do not use bullet points or lists.
            """)
    @UserMessage("""
            Here are the most popular items ordered in the past hour at our coffeeshop:
            {orderData}
            Write a short, engaging summary of what is trending right now.
            """)
    String generateSummary(String orderData);
}
