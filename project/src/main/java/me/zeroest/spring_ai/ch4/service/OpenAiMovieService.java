package me.zeroest.spring_ai.ch4.service;

import lombok.extern.slf4j.Slf4j;
import me.zeroest.spring_ai.ch4.jev.JevClient;
import me.zeroest.spring_ai.ch4.model.Genre;
import me.zeroest.spring_ai.ch4.model.Movie;
import me.zeroest.spring_ai.ch4.model.ReviewAnalysis;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OpenAiMovieService implements MovieService {

    private final ChatClient chatClient;

    private final JevClient jevClient;

    public OpenAiMovieService(ChatClient.Builder builder, JevClient jevClient) {
        this.chatClient = builder.build();
        this.jevClient = jevClient;
    }

    @Override
    public Movie findMovie(String title) {
        return chatClient.prompt()
                .user(u -> u.text("영화 {title}의 제목, 개봉연도, 감독을 알려줘")
                        .param("title", title))
                .call()
                .entity(Movie.class);
    }

    @Override
    public List<Movie> findMoviesByDirector(String director, int count) {
        return chatClient.prompt()
                .user(u -> u.text("감독 {director}의 대표작 {count}편을 알려줘")
                        .param("director", director)
                        .param("count", count))
                .call()
                .entity(new ParameterizedTypeReference<>() {
                });
    }

    /**
     * 문자열로 JSON을 직접 요청하는 방식
     * <p>
     * response example
     * 아래는 영화 "기생충"에 대한 정보를 JSON 형식으로 표현한 것입니다.
     * <p>
     * ```json
     * {
     * "title": "기생충",
     * "year": 2019,
     * "director": "봉준호"
     * }
     * ```
     */
    @Override
    public String askRawJsonTrap(String title) {
        String raw = chatClient.prompt()
                .user(u -> u.text("영화 {title}의 정보를 title, year, director 필드를 가진 JSON으로 알려줘")
                        .param("title", title))
                .call()
                .content();

        log.info("Trap raw: {}", raw);
        return raw;
    }

    /**
     * 프롬프트에 마크다운 금지를 명시
     * <p>
     * response example
     * {
     * "title": "기생충",
     * "year": 2019,
     * "director": "봉준호"
     * }
     */
    @Override
    public String askRawJsonFixed(String title) {
        String raw = chatClient.prompt()
                .user(u -> u.text("""
                                영화 {title}의 정보를 title, year, director 필드를 가진 JSON으로 알려줘.
                                Response in JSON format without markdown tags.
                                """)
                        .param("title", title))
                .call()
                .content();

        log.info("Fixed raw: {}", raw);
        return raw;
    }

    /**
     * [S10 강의 노트용] entity()가 프롬프트 뒤에 자동으로 붙이는
     * 포맷 지시문(JSON 스키마)을 문자열로 반환합니다.
     * "마법이 아니라 자동화"임을 보여줄 때 사용하세요.
     */
    @Override
    public String describeFormatMovie() {
        return new BeanOutputConverter<>(Movie.class).getFormat();
    }

    @Override
    public String describeFormatReviewAnalysis() {
        return new BeanOutputConverter<>(ReviewAnalysis.class).getFormat();
    }

    /**
     * [S10-대응②와 비교] LLM + entity() — 스키마를 "부탁"하는 방식.
     * 대부분 잘 되지만 enum에 없는 값이 오면 파싱 예외가 날 수 있습니다.
     */
    public ReviewAnalysis analyzeReviewWithLlm(String review) {
        return chatClient.prompt()
                .user(u -> u.text("""
                        다음 영화 리뷰를 분석해줘.
                        sentiment는 0(매우 부정) ~ 4(매우 긍정),
                        confidence는 null 로 둬.
                        리뷰: {review}
                        """).param("review", review))
                .call()
                .entity(ReviewAnalysis.class);
    }

    /**
     * [S10-대응③] Jev — 보기 중에서만 고르므로 형식 오류가 구조적으로 불가능.
     * criteria를 enum에서 만들기 때문에 응답은 항상 Genre.valueOf()로 변환됩니다.
     */
    public ReviewAnalysis analyzeReviewWithJev(String review) {
        Map<String, String> genreCriteria = new LinkedHashMap<>();
        for (Genre g : Genre.values()) {
            genreCriteria.put(g.name(), g.description());
        }

        Map<String, JevClient.Decision> answers = jevClient.decide(review, Map.of(
                "genre", Map.of(
                        "type", "choice",
                        "instructions", "리뷰가 다루는 영화의 장르는?",
                        "criteria", genreCriteria
                ),
                "sentiment", Map.of(
                        "type", "score",
                        "instructions", "리뷰 작성자의 영화 평가는?",
                        "criteria", List.of("매우 부정", "부정", "보통", "긍정", "매우 긍정")
                ),
                "spoiler", Map.of(
                        "type", "noul",
                        "instructions", "리뷰가 결말이나 반전을 드러내는가?"
                )
        ));

        JevClient.Decision genre = answers.get("genre");
        JevClient.Decision sentiment = answers.get("sentiment");
        JevClient.Decision spoiler = answers.get("spoiler");

        return new ReviewAnalysis(
                Genre.valueOf(genre.choice()),
                sentiment.score(),
                spoiler.noul() >= 0.5,
                genre.confidence()
        );
    }

}
