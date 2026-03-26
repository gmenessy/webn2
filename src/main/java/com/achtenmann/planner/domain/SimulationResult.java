package com.achtenmann.planner.domain;

import java.util.ArrayList;
import java.util.List;

public class SimulationResult {
    private String synthesis;
    private List<String> pros;
    private List<String> cons;
    private List<String> risks;
    private List<String> recommendations;

    public SimulationResult() {
        this.pros = new ArrayList<>();
        this.cons = new ArrayList<>();
        this.risks = new ArrayList<>();
        this.recommendations = new ArrayList<>();
    }

    public String getSynthesis() {
        return synthesis;
    }

    public void setSynthesis(String synthesis) {
        this.synthesis = synthesis;
    }

    public List<String> getPros() {
        return pros;
    }

    public void setPros(List<String> pros) {
        this.pros = pros;
    }

    public List<String> getCons() {
        return cons;
    }

    public void setCons(List<String> cons) {
        this.cons = cons;
    }

    public List<String> getRisks() {
        return risks;
    }

    public void setRisks(List<String> risks) {
        this.risks = risks;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
}
