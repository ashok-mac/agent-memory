package org.dev.a2a;

import dev.langchain4j.agentic.observability.AgentMonitor;
import dev.langchain4j.agentic.observability.HtmlReportGenerator;
import dev.langchain4j.agentic.observability.MonitoredExecution;
import io.a2a.server.agentexecution.AgentExecutor;
import io.a2a.spec.AgentCapabilities;
import io.a2a.spec.AgentCard;
import org.dev.agent.PersonalDietSupervisorAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

import static org.dev.a2a.Langchain4jAgentExecutor.extractTextFromMessage;

@Configuration
public class A2AConfig {

    private static final Logger log = LoggerFactory.getLogger(A2AConfig.class);

    @Bean
    public AgentCard agentCard(@Value("${server.port}") int port,
                               @Value("${server.servlet.context-path}") String contextPath) {
        return new AgentCard.Builder()
                .description("Personal Diet Recommendation Agent")
                .version("1.0.0")
                .name("PersonalDietAgent")
                .url("http://127.0.0.1:"+port+contextPath+"/")
                .capabilities(new AgentCapabilities.Builder()
                        .streaming(false)
                        .build())
                .skills(List.of())
                .defaultOutputModes(List.of("text"))
                .defaultInputModes(List.of("text"))
                .protocolVersion("1.0")
                .build();
    }

    @Bean
    public AgentExecutor agentExecutor(PersonalDietSupervisorAgent personalDietSupervisorAgent,
                                       AgentMonitor agentMonitor) {
        return new Langchain4jAgentExecutor(requestContext -> {
            try{
                String result = personalDietSupervisorAgent.recommendDiet(requestContext.getTaskId(),extractTextFromMessage(requestContext.getMessage()));
                List<MonitoredExecution> executions = agentMonitor.successfulExecutionsFor(requestContext.getTaskId());
                if(!executions.isEmpty()){
                    MonitoredExecution execution = executions.get(executions.size()-1);
                    HtmlReportGenerator.generateReport(agentMonitor, Path.of("review-loop.html"));


                    log.info(execution.toString());
                }
                return result;
            }finally {
                log.info("Execution finished.");
            }
        }

        );
    }
}
