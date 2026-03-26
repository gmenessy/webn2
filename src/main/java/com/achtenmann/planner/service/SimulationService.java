package com.achtenmann.planner.service;

import com.achtenmann.planner.domain.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class SimulationService {

    private final OpenAIService openAIService;
    private final ObjectMapper objectMapper;

    public SimulationService(OpenAIService openAIService) {
        this.openAIService = openAIService;
        this.objectMapper = new ObjectMapper();
    }

    public List<Agent> generateAgents() {
        List<Agent> agents = new ArrayList<>();
        agents.add(new Agent("1", "Analyst Alpha", "Analyst", "Daten & Fakten", "analytisch", false));
        agents.add(new Agent("2", "Ökonom Beta", "Ökonom", "Finanzen & Markt", "pragmatisch", false));
        agents.add(new Agent("3", "Ethiker Gamma", "Ethiker", "Moral & Gesellschaft", "skeptisch", false));
        agents.add(new Agent("4", "Ingenieur Delta", "Ingenieur", "Technologie & Machbarkeit", "lösungsorientiert", false));
        agents.add(new Agent("5", "Stratege Epsilon", "Stratege", "Langfristige Planung", "kreativ", false));
        agents.add(new Agent("6", "Psychologe Zeta", "Psychologe", "Menschliches Verhalten", "empathisch", false));
        agents.add(new Agent("7", "Jurist Eta", "Jurist", "Recht & Compliance", "konservativ", false));

        // Der Achte Mann
        agents.add(new Agent("8", "Achter Mann", "Advocatus Diaboli", "Systematische Kritik", "kritisch, konfrontativ", true));
        return agents;
    }

    public void runSimulation(Case simulationCase, List<Agent> agents, int numRounds) {
        String caseContext = "Titel: " + simulationCase.getTitle() + "\n" +
                             "Beschreibung: " + simulationCase.getDescription() + "\n" +
                             "Fragestellung: " + simulationCase.getQuestion() + "\n" +
                             "Dokument-Kontext: " + (simulationCase.getDocumentText() != null ? simulationCase.getDocumentText() : "Kein zusätzliches Dokument.");

        List<Agent> consensusAgents = agents.stream().filter(a -> !a.isTenthMan()).collect(Collectors.toList());
        Agent tenthMan = agents.stream().filter(Agent::isTenthMan).findFirst().orElseThrow(() -> new RuntimeException("Tenth Man missing"));

        String previousTenthManCritique = "";

        for (int roundNum = 1; roundNum <= numRounds; roundNum++) {
            DiscussionRound round = new DiscussionRound();
            round.setRoundNumber(roundNum);

            // Phase 1: Die 7 Konsens-Agenten analysieren
            List<CompletableFuture<AgentResponse>> futures = new ArrayList<>();
            for (Agent agent : consensusAgents) {
                String promptUser = caseContext;
                if (roundNum > 1 && !previousTenthManCritique.isEmpty()) {
                    promptUser += "\n\nKritik aus der letzten Runde vom 'Achten Mann':\n" + previousTenthManCritique + "\nBitte beziehe diese Kritik in deine neue Antwort ein und verteidige/überdenke deine Position.";
                }

                String systemPrompt = String.format("Du bist ein Experte. Deine Rolle: %s. Dein Fokus: %s. Dein Denkstil: %s.", agent.getRole(), agent.getFocus(), agent.getStyle());
                final String pUser = promptUser;

                CompletableFuture<AgentResponse> futureResponse = CompletableFuture.supplyAsync(() -> {
                    String responseContent = openAIService.generateResponse(systemPrompt, pUser);
                    return new AgentResponse(agent.getId(), agent.getName(), responseContent);
                });
                futures.add(futureResponse);
            }

            List<AgentResponse> responses = futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
            round.setAgentResponses(responses);

            // Phase 2: Konsensbildung
            String consensusPromptUser = caseContext + "\n\nHier sind die Meinungen der Experten:\n";
            for (AgentResponse resp : responses) {
                consensusPromptUser += resp.getAgentName() + ": " + resp.getContent() + "\n\n";
            }
            consensusPromptUser += "Fasse diese Meinungen zu einem gemeinsamen Konsens zusammen.";
            String consensusSystemPrompt = "Du bist der Aggregator. Fasse die Expertenmeinungen sachlich und neutral zusammen. Finde den gemeinsamen Nenner.";
            String consensus = openAIService.generateResponse(consensusSystemPrompt, consensusPromptUser);
            round.setConsensus(consensus);

            // Phase 3: Dissens (Achter Mann)
            String tenthManSystemPrompt = "Du bist der 'Achte Mann'. Deine Aufgabe ist es, die Tenth Man Rule anzuwenden. Du musst den aktuellen Konsens systematisch hinterfragen, Schwächen finden und Worst-Case-Szenarien aufzeigen. Sei kritisch, analytisch und schonungslos.";
            String tenthManPromptUser = caseContext + "\n\nAktueller Konsens:\n" + consensus + "\n\nÜbe systematische Kritik an diesem Konsens.";
            String critique = openAIService.generateResponse(tenthManSystemPrompt, tenthManPromptUser);
            round.setTenthManCritique(new AgentResponse(tenthMan.getId(), tenthMan.getName(), critique));

            previousTenthManCritique = critique;

            simulationCase.getRounds().add(round);
        }

        // Phase 4: Synthese
        String synthesisSystemPrompt = "Du bist der finale Synthesizer. Deine Aufgabe ist es, ein finales JSON-Ergebnis zu liefern basierend auf der Diskussion. Die Struktur muss strikt JSON sein mit den Feldern: 'synthesis' (String), 'pros' (List<String>), 'cons' (List<String>), 'risks' (List<String>), 'recommendations' (List<String>). Wichtig: Gib *nur* das JSON-Objekt zurück, ohne umschließende Markdown-Blöcke (kein ```json).";

        StringBuilder synthesisContext = new StringBuilder(caseContext + "\n\nHier ist die Zusammenfassung der letzten Runde:\n");
        DiscussionRound lastRound = simulationCase.getRounds().get(simulationCase.getRounds().size() - 1);
        synthesisContext.append("Letzter Konsens: ").append(lastRound.getConsensus()).append("\n\n");
        synthesisContext.append("Letzte Kritik (Achter Mann): ").append(lastRound.getTenthManCritique().getContent()).append("\n\n");
        synthesisContext.append("Erstelle das finale Ergebnis im JSON-Format.");

        String rawResult = openAIService.generateResponse(synthesisSystemPrompt, synthesisContext.toString());

        try {
            rawResult = rawResult.trim();
            if(rawResult.startsWith("```json")) {
                rawResult = rawResult.substring(7);
            }
            if(rawResult.endsWith("```")) {
                rawResult = rawResult.substring(0, rawResult.length() - 3);
            }
            SimulationResult finalResult = objectMapper.readValue(rawResult, SimulationResult.class);
            simulationCase.setFinalResult(finalResult);
        } catch (Exception e) {
            System.err.println("Konnte Synthese nicht als JSON parsen. Fallback wird verwendet. String war: " + rawResult);
            e.printStackTrace();
            SimulationResult fallback = new SimulationResult();
            fallback.setSynthesis("Fehler beim Parsen der Synthese. Resultat war: " + rawResult);
            simulationCase.setFinalResult(fallback);
        }
    }
}
