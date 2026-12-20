package me.zeroest.spring_ai.ch6.controller;

import lombok.RequiredArgsConstructor;
import me.zeroest.spring_ai.ch6.SimilarityDemo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/s06/similarity")
@RestController
public class SimilarityController {

    private final SimilarityDemo similarityService;

    @GetMapping
    public void similarity() {
        similarityService.run();
    }

}
