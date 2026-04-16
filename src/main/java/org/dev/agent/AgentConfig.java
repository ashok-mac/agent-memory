package org.dev.agent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.observability.AgentMonitor;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public AgentMonitor agentMonitor() {
        return new AgentMonitor();
    }

    @Bean
    public IndianCuisineDietAgent  indianCuisineDietAgent(ChatModel chatModel) {
        return AgenticServices
                .agentBuilder(IndianCuisineDietAgent.class)
                .chatModel(chatModel)
                //Short Term Memory to Store Session
                .chatMemoryProvider(memoryId-> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .build())
                .outputKey("dietRecommendation")
                .build();
    }
    @Bean
    public ChineseCuisineDietAgent  chineseCuisineDietAgent(ChatModel chatModel) {
        return AgenticServices
                .agentBuilder(ChineseCuisineDietAgent.class)
                .chatModel(chatModel)
                //Short Term Memory to Store Session
                .chatMemoryProvider(memoryId-> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .build())
                .outputKey("dietRecommendation")
                .build();
    }

    @Bean
    public DietOutputFormaterAgent  dietOutputFormaterAgent(ChatModel chatModel) {
        return AgenticServices
                .agentBuilder(DietOutputFormaterAgent.class)
                .chatModel(chatModel)
                //Short Term Memory to Store Session
                .chatMemoryProvider(memoryId-> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .build())
                .outputKey("formattedDietRecommendation")
                .build();
    }

    @Bean
    public PersonalDietSupervisorAgent personalDietSupervisorAgent(ChatModel chatModel,
                                                                   AgentMonitor agentMonitor,
                                                                   DietOutputFormaterAgent dietOutputFormaterAgent,
                                                                   IndianCuisineDietAgent indianCuisineDietAgent,
                                                                   ChineseCuisineDietAgent chineseCuisineDietAgent) {
        return AgenticServices
                .supervisorBuilder(PersonalDietSupervisorAgent.class)
                .chatModel(chatModel)
                //Short Term Memory to Store Session
                .chatMemoryProvider(memoryId-> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .build())
                .subAgents(indianCuisineDietAgent,chineseCuisineDietAgent,dietOutputFormaterAgent)
                .listener(agentMonitor)
                .build();
    }
}
