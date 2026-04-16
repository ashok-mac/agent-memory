package org.dev.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.agentic.scope.AgenticScopeAccess;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.V;

public interface PersonalDietSupervisorAgent extends AgenticScopeAccess {

        @Agent
        String recommendDiet(@MemoryId String memoryId, @V("request")String request);
}
