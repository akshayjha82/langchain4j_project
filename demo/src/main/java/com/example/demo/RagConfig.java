package com.example.demo;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration // Tells Spring: "Hey, run this setup when the application starts!"
public class RagConfig {

    // @Bean means "Spring, please manage this object so I can use it anywhere."
    @Bean
    public PolicyAssistant policyAssistant(ChatLanguageModel chatLanguageModel) {

        // 1. Load the document from resources
        Path documentPath = Paths.get("C:\\Users\\DELL\\Downloads\\langchain_project2\\demo\\src\\main\\resources\\company_policy.txt");
        Document document = FileSystemDocumentLoader.loadDocument(documentPath, new TextDocumentParser());

        // 2. Create an in-memory database to hold the document
        EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // 3. Ingestor: Reads the document, converts it to vectors, and saves it to the database
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(dev.langchain4j.data.document.splitter.DocumentSplitters.recursive(300, 0))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(document);

        // 4. Retriever: How the AI will fetch the data when asked a question
        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(2) // Get the top 2 most relevant chunks of text
                .minScore(0.5)
                .build();

        // 5. Build the final AI Service and connect everything
        return AiServices.builder(PolicyAssistant.class)
                .chatLanguageModel(chatLanguageModel) // Provided automatically by our pom.xml + API key
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10)) // Remembers context
                .contentRetriever(contentRetriever) // Gives it RAG powers
                .build();
    }
}