package com.devbridge.devassist.controller;

import com.devbridge.devassist.dto.AskRequest;
import com.devbridge.devassist.dto.AskResponse;
import com.devbridge.devassist.dto.IndexStatusResponse;
import com.devbridge.devassist.service.AnswerService;
import com.devbridge.devassist.service.CodeIndexService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final CodeIndexService codeIndexService;
    private final AnswerService answerService;

    public RagController(CodeIndexService codeIndexService, AnswerService answerService) {
        this.codeIndexService = codeIndexService;
        this.answerService = answerService;
    }

    @PostMapping("/index")
    public IndexStatusResponse rebuildIndex() {
        return codeIndexService.rebuildIndex();
    }

    @GetMapping("/status")
    public IndexStatusResponse status() {
        return codeIndexService.status();
    }

    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        return answerService.answer(request.getQuestion());
    }
}
