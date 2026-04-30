package com.adaptiverag.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteIdentifier {
    @Description("The destination route: 'web_search', 'vectorstore', or 'general'.")
    private String route;
}
