package me.zeroest.spring_ai.ch6.controller;

import lombok.RequiredArgsConstructor;
import me.zeroest.spring_ai.ch6.MiniRagDemo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/s06/mini-rag")
@RestController
public class MiniRagController {

    private final MiniRagDemo miniRagService;

    @GetMapping
    public void miniRag() {
        miniRagService.run();
    }

}
