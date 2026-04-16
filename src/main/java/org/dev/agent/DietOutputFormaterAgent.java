package org.dev.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.scope.AgenticScopeAccess;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface DietOutputFormaterAgent extends AgenticScopeAccess {

    @SystemMessage("""
            You are a helpful, friendly assistant specializing in formating the diet recommendation.
            You provide formatted diet recommendations based on plain diet recommendations you got.
            
            Instructions:
            1. Format the diet recommendation clearly and highlight the fruits,vegetables, meat if any in Bold .
            2. Return your final answer to the user.
            
            """)
    @UserMessage("{{dietRecommendation}}")
    @Agent(name = "DietOutputFormaterAgent", description = "An agent that provides personalized Chinese cuisine diet " +
            "recommendations based on user preferences.",
            outputKey = "formattedDietRecommendation")
    String recommendChineseDiet(@MemoryId String dietId, @V("dietRecommendation")String dietRecommendation);
}