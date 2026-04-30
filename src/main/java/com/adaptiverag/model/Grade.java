package com.adaptiverag.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Grade {
    @Description("Binary score 'yes' or 'no' to indicate whether the document is relevant to the question.")
    private String binaryScore;
}
