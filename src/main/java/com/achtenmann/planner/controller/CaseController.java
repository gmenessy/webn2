package com.achtenmann.planner.controller;

import com.achtenmann.planner.domain.Agent;
import com.achtenmann.planner.domain.Case;
import com.achtenmann.planner.service.SimulationService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final SimulationService simulationService;
    private final Map<String, Case> caseDatabase = new HashMap<>(); // In-Memory DB

    public CaseController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping
    public ResponseEntity<Case> createCase(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("question") String question,
            @RequestParam(value = "file", required = false) MultipartFile file) {

        Case newCase = new Case();
        newCase.setId(UUID.randomUUID().toString());
        newCase.setTitle(title);
        newCase.setDescription(description);
        newCase.setQuestion(question);

        if (file != null && !file.isEmpty()) {
            try {
                if (file.getOriginalFilename() != null && file.getOriginalFilename().endsWith(".pdf")) {
                    try (InputStream is = file.getInputStream();
                         PDDocument document = PDDocument.load(is)) {
                        PDFTextStripper stripper = new PDFTextStripper();
                        String text = stripper.getText(document);
                        newCase.setDocumentText(text);
                    }
                } else {
                    newCase.setDocumentText(new String(file.getBytes()));
                }
            } catch (Exception e) {
                e.printStackTrace();
                newCase.setDocumentText("Fehler beim Verarbeiten des Dokuments.");
            }
        }

        caseDatabase.put(newCase.getId(), newCase);
        return ResponseEntity.ok(newCase);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Case> getCase(@PathVariable String id) {
        Case c = caseDatabase.get(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(c);
    }

    @PostMapping("/{id}/simulate")
    public ResponseEntity<Case> simulateCase(@PathVariable String id, @RequestParam(defaultValue = "1") int rounds) {
        Case c = caseDatabase.get(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }

        List<Agent> agents = simulationService.generateAgents();

        // Execute simulation (in a real app this might be async with a job status, but for MVP we block)
        simulationService.runSimulation(c, agents, rounds);

        return ResponseEntity.ok(c);
    }

    @GetMapping("/agents")
    public ResponseEntity<List<Agent>> getAgents() {
        return ResponseEntity.ok(simulationService.generateAgents());
    }
}
