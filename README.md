# Adaptive RAG

Adaptive RAG is an intelligent, dynamically-routing Retrieval-Augmented Generation (RAG) system built with Java and Spring Boot. It enhances large language model (LLM) interactions by intelligently deciding the best strategy to answer user queries based on their context and complexity.

## Features

- **Intelligent Routing**: Automatically evaluates incoming user queries and routes them to the most appropriate processing pipeline (e.g., retrieving from a vector database, performing a web search, or answering directly).
- **Document Grading**: Evaluates retrieved documents for relevance to the user's query, filtering out noise and ensuring high-quality context for the LLM.
- **Chat Memory Management**: Maintains conversation history and session context across interactions, allowing for multi-turn, context-aware conversations.
- **Spring Boot Ecosystem**: Built on a robust Spring Boot foundation, making it easy to deploy, configure, and scale.

## Core Architecture

- **Orchestrator**: The core brain of the system that manages the workflow—from query routing to document retrieval, grading, and final answer generation.
- **Document Service**: Manages document ingestion and retrieval, interfacing with the underlying vector store.
- **Memory Service**: Handles the persistence and retrieval of chat histories per session.
- **REST Controller**: Exposes clean API endpoints for interacting with the system.

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- API keys for your configured LLM provider

## Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/RajdeepSengupta16/AdaptiveRagJAVA.git
   cd AdaptiveRagJAVA
   ```

2. **Configure your environment:**
   Update `src/main/resources/application.yml` with your specific AI provider credentials and database configurations.

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   *Alternatively, package and run the jar:*
   ```bash
   mvn clean package
   java -jar target/AdaptiveRagJava-0.0.1-SNAPSHOT.jar
   ```

4. **Interact with the API:**
   Send a query payload to the application's REST endpoints to test the intelligent retrieval generation!
