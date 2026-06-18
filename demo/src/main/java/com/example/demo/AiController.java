package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController // Tells Spring this class handles web requests
public class AiController {

    private final PolicyAssistant policyAssistant;

    // We "inject" the Assistant we built in RagConfig into this controller
    public AiController(PolicyAssistant policyAssistant) {
        this.policyAssistant = policyAssistant;
    }

    // This creates an endpoint at http://localhost:8080/ask
    @GetMapping("/ask")
    public String askQuestion(@RequestParam String question) {
        // We pass the user's question to the AI, and return its response!
        return policyAssistant.chat(question);
    }
}