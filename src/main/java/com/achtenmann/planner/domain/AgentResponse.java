package com.achtenmann.planner.domain;

public class AgentResponse {
    private String agentId;
    private String agentName;
    private String content;

    public AgentResponse() {}

    public AgentResponse(String agentId, String agentName, String content) {
        this.agentId = agentId;
        this.agentName = agentName;
        this.content = content;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
