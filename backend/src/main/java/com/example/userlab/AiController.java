package com.example.userlab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final RagService ragService;
    private final LlmService llmService;

    public AiController(RagService ragService, LlmService llmService) {
        this.ragService = ragService;
        this.llmService = llmService;
    }

    public record AskRequest(
            @NotBlank(message = "question must not be blank")
            @Size(max = 500, message = "question length must be <= 500")
            String question
    ) {}

    @PostMapping("/ask")
    @PreAuthorize("hasAuthority('ai:ask')")
    public Map<String, Object> ask(@Valid @RequestBody AskRequest req) {
        List<RagService.Snippet> top2 = ragService.searchTop2(req.question());
        String answer = llmService.askWithContext(req.question(), top2);
        List<Map<String, Object>> sources = top2.stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.id(),
                        "score", Math.round(s.score() * 1000.0) / 1000.0
                ))
                .toList();
        return Map.of(
                "answer", answer,
                "sources", sources
        );
    }
}
