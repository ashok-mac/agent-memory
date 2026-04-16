package org.dev.a2a;

import io.a2a.server.agentexecution.AgentExecutor;
import io.a2a.server.agentexecution.RequestContext;
import io.a2a.server.events.EventQueue;
import io.a2a.server.tasks.TaskUpdater;
import io.a2a.spec.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

public class Langchain4jAgentExecutor implements AgentExecutor {

    private final Logger log = LoggerFactory.getLogger(Langchain4jAgentExecutor.class);
    private final Langchain4jAgentExecutorHandler langchain4jAgentExecutorHandler;

    public Langchain4jAgentExecutor(Langchain4jAgentExecutorHandler langchain4jAgentExecutorHandler) {
        this.langchain4jAgentExecutorHandler = langchain4jAgentExecutorHandler;
    }

    public static String extractTextFromMessage(Message message) {
        return message != null && message.getParts() != null ? ((String) message.getParts()
                .stream()
                .filter(part -> part instanceof TextPart)
                .map(part -> ((TextPart) part).getText())
                .collect(Collectors.joining()))
                .trim() : "";
    }

    @Override
    public void execute(RequestContext context, EventQueue eventQueue) throws JSONRPCError {
        TaskUpdater updater = new TaskUpdater(context, eventQueue);

        try {
            if (context.getTask() == null) {
                updater.submit();
            }

            updater.startWork();
            String response = this.langchain4jAgentExecutorHandler.execute(context);
            log.info("AI Response: {}", response);
            updater.addArtifact(List.of(new TextPart(response)), null, null, null);
            updater.complete();
        } catch (Exception e) {
            log.error("Error executing agent task", e);
            throw new JSONRPCError(-32603, "Agent execution failed: " + e.getMessage(), null);
        }
    }

    @Override
    public void cancel(RequestContext context, EventQueue eventQueue) throws JSONRPCError {
        log.info("Cancelling task: {}", context.getTaskId());
        Task task = context.getTask();
        if (task.getStatus().state() == TaskState.CANCELED) {
            throw new JSONRPCError(-32000, "Task is already canceled", null);
        } else if (task.getStatus().state() == TaskState.COMPLETED) {
            throw new JSONRPCError(-32001, "Task is already completed and cannot be canceled", null);
        } else {
            TaskUpdater updater = new TaskUpdater(context, eventQueue);
            updater.cancel();
        }
    }
}
