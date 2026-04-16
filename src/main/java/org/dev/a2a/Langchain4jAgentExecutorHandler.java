package org.dev.a2a;

import io.a2a.server.agentexecution.RequestContext;

@FunctionalInterface
public interface Langchain4jAgentExecutorHandler {

    String execute(RequestContext context);
}
