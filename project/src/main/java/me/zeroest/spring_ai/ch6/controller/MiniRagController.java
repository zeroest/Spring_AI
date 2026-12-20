package me.zeroest.spring_ai.ch6.controller;

import lombok.RequiredArgsConstructor;
import me.zeroest.spring_ai.ch6.MiniRagDemo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/s06/mini-rag")
@RestController
public class MiniRagController {

    private final MiniRagDemo miniRagService;

    @GetMapping
    public String miniRag(
            @RequestParam(defaultValue = "연차 휴가는 며칠이고 언제까지 사용해야 하나요?")
            String question
    ) {
        return miniRagService.run(question);
    }

}
