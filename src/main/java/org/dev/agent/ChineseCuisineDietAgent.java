package org.dev.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.scope.AgenticScopeAccess;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ChineseCuisineDietAgent extends AgenticScopeAccess {

    @SystemMessage("""
            You are a helpful, friendly assistant specializing in Chinese cuisine.
            You provide personalized diet recommendations based on user preferences, dietary restrictions, and health goals.
            
            Instructions:
            1. Answer the diet recommendation clearly and concisely.
            2. Personalize the recommendation based on the user's preferences and dietary restrictions.
            3. Include a variety of Chinese dishes that align with the user's preferences and restrictions.
            4. Return your final answer to the user.
            
            """)
    @UserMessage("{{dietPreference}}")
    @Agent(name = "ChineseCuisineDietAgent", description = "An agent that provides personalized Chinese cuisine diet " +
            "recommendations based on user preferences.",
            outputKey = "dietRecommendation")
    String recommendChineseDiet(@MemoryId String dietId, @V("dietPreference")String dietPreference);
}