package me.zeroest.spring_ai.ch6;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** --demo 인자에 따라 해당 데모를 실행한다. */
@Slf4j
//@Component
public class DemoRunner implements ApplicationRunner {

    private final SimilarityDemo similarityDemo;
    private final ChunkingDemo chunkingDemo;
    private final MiniRagDemo miniRagDemo;

    public DemoRunner(SimilarityDemo similarityDemo,
                      ChunkingDemo chunkingDemo,
                      MiniRagDemo miniRagDemo) {
        this.similarityDemo = similarityDemo;
        this.chunkingDemo = chunkingDemo;
        this.miniRagDemo = miniRagDemo;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<String> demos = args.getOptionValues("demo");
        String demo = (demos == null || demos.isEmpty()) ? "similarity" : demos.get(0);

        log.info("");
        switch (demo) {
            case "similarity" -> similarityDemo.run();
            case "chunking"   -> chunkingDemo.run();
            case "minirag"    -> miniRagDemo.run("연차 휴가는 며칠이고 언제까지 사용해야 하나요?");
            default -> {
                log.info("알 수 없는 데모: " + demo);
                log.info("사용 가능: similarity | chunking | minirag");
            }
        }
        log.info("");
    }
}