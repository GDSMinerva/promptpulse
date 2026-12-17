package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.service.AiAssistantService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService assistant;

    public AiController(AiAssistantService assistant) { this.assistant = assistant; }

    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        String answer = assistant.ask(request.question(), request.conversationId());
        return new AiAskResponse(request.conversationId(), answer);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question,
                               @RequestParam String conversationId) {
        return assistant.stream(question, conversationId);
    }
}
