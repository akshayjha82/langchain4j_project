package com.example.demo;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

// This interface acts as the blueprint for our AI.
public interface PolicyAssistant {

    // The SystemMessage tells the AI how to behave.
    @SystemMessage("You are a helpful HR assistant. Answer questions based ONLY on the provided information.")
    String chat(@UserMessage String userMessage);
}
