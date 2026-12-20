package me.zeroest.spring_ai.ch6.controller;

import lombok.RequiredArgsConstructor;
import me.zeroest.spring_ai.ch6.ChunkingDemo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/s06/chunking")
@RestController
public class ChunkingController {

    private final ChunkingDemo chunkingService;

    @GetMapping
    public void chunking() {
        chunkingService.run();
    }

}
