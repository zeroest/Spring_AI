package me.zeroest.spring_ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;

@Slf4j
//@Component
public class AiRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    public AiRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    // prompt -> user/system -> call/stream -> content/entity
    @Override
    public void run(String... args) throws Exception {
        String question = "Spring AI를 한 문장으로 정의해줘";
        String answer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        log.info("Answer: {}", answer);
    }

}
