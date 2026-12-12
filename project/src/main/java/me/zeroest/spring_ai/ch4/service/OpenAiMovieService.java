package me.zeroest.spring_ai.ch4.service;

import lombok.extern.slf4j.Slf4j;
import me.zeroest.spring_ai.ch4.model.Movie;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class OpenAiMovieService implements MovieService {

    private final ChatClient chatClient;

    public OpenAiMovieService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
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

    @Override
    public String describeFormat() {
        return "";
    }

}
