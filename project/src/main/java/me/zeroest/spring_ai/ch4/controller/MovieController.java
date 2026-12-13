package me.zeroest.spring_ai.ch4.controller;

import me.zeroest.spring_ai.ch4.jev.JevClient;
import me.zeroest.spring_ai.ch4.model.Movie;
import me.zeroest.spring_ai.ch4.model.ReviewAnalysis;
import me.zeroest.spring_ai.ch4.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movieService;
    private final JevClient jevClient;

    public MovieController(MovieService movieService, JevClient jevClient) {
        this.movieService = movieService;
        this.jevClient = jevClient;
    }

    @GetMapping("/one")
    public Movie one(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.findMovie(title);
    }

    @GetMapping("/by-director")
    public List<Movie> byDirector(@RequestParam(defaultValue = "봉준호") String director,
                                  @RequestParam(defaultValue = "3") int count) {
        return movieService.findMoviesByDirector(director, count);
    }

    @GetMapping("/raw-json-trap")
    public String rawJsonTrap(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.askRawJsonTrap(title);
    }

    @GetMapping("/raw-json-fixed")
    public String rawJsonFixed(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.askRawJsonFixed(title);
    }

    /** [S8~S10 노트] entity()가 자동 주입하는 포맷 지시문(JSON 스키마) 확인 */
    @GetMapping("/format/movie")
    public String formatMovie() {
        return movieService.describeFormatMovie();
    }

    @GetMapping("/format/reviewAnanlysis")
    public String formatReviewAnalysis() {
        return movieService.describeFormatReviewAnalysis();
    }

    /** [S10-비교] 같은 리뷰를 LLM entity()로 분석. 예) POST /api/movies/review/llm */
    @PostMapping("/review/llm")
    public ReviewAnalysis reviewLlm(@RequestBody String review) {
        return movieService.analyzeReviewWithLlm(review);
    }

    /** [S10-비교] 같은 리뷰를 Jev로 분석. jev.enabled=false면 503 */
    @PostMapping("/review/jev")
    public ReviewAnalysis reviewJev(@RequestBody String review) {
        if (!jevClient.enabled()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "jev.enabled=false");
        }
        return movieService.analyzeReviewWithJev(review);
    }

}
