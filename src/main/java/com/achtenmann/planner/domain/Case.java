package com.achtenmann.planner.domain;

import java.util.ArrayList;
import java.util.List;

public class Case {
    private String id;
    private String title;
    private String description;
    private String question;
    private String documentText;
    private List<DiscussionRound> rounds;
    private SimulationResult finalResult;

    public Case() {
        this.rounds = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDocumentText() {
        return documentText;
    }

    public void setDocumentText(String documentText) {
        this.documentText = documentText;
    }

    public List<DiscussionRound> getRounds() {
        return rounds;
    }

    public void setRounds(List<DiscussionRound> rounds) {
        this.rounds = rounds;
    }

    public SimulationResult getFinalResult() {
        return finalResult;
    }

    public void setFinalResult(SimulationResult finalResult) {
        this.finalResult = finalResult;
    }
}
