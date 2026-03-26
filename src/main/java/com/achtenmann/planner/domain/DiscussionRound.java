package com.achtenmann.planner.domain;

import java.util.ArrayList;
import java.util.List;

public class DiscussionRound {
    private int roundNumber;
    private List<AgentResponse> agentResponses;
    private String consensus;
    private AgentResponse tenthManCritique;

    public DiscussionRound() {
        this.agentResponses = new ArrayList<>();
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public List<AgentResponse> getAgentResponses() {
        return agentResponses;
    }

    public void setAgentResponses(List<AgentResponse> agentResponses) {
        this.agentResponses = agentResponses;
    }

    public void addAgentResponse(AgentResponse response) {
        this.agentResponses.add(response);
    }

    public String getConsensus() {
        return consensus;
    }

    public void setConsensus(String consensus) {
        this.consensus = consensus;
    }

    public AgentResponse getTenthManCritique() {
        return tenthManCritique;
    }

    public void setTenthManCritique(AgentResponse tenthManCritique) {
        this.tenthManCritique = tenthManCritique;
    }
}
