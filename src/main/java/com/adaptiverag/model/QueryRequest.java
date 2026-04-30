package com.adaptiverag.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class QueryRequest {
    private String query;
    @JsonProperty("session_id")
    private String sessionId;
}
