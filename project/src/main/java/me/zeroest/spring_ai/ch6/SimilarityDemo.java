package me.zeroest.spring_ai.ch6;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 데모 (1) 임베딩 유사도
 * <p>
 * 교안 10장의 "고양이 / 강아지 / 동물 / 자동차" 예시를 실제 수치로 확인한다.
 * 슬라이드의 예시값(0.86 / 0.79 / 0.21)과 비교하며
 * "절대값이 아니라 순위와 격차가 의미 있다"는 감각을 잡는 것이 목적.
 */
@Slf4j
@Component
public class SimilarityDemo {

    private final EmbeddingModel embeddingModel;

    public SimilarityDemo(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public void run() {
        log.info("=== 데모 (1) 임베딩 유사도 ===\n");

        String query = "고양이";
        Map<String, String> candidates = new LinkedHashMap<>();
        candidates.put("강아지", "강아지");
        candidates.put("동물", "동물");
        candidates.put("반려묘를 키우는 법", "반려묘를 키우는 법");
        candidates.put("자동차", "자동차");
        candidates.put("주식 투자 전략", "주식 투자 전략");

        // embedding
        float[] queryVector = embeddingModel.embed(query);
        log.info("질의: \"{}\" (임베딩 차원: {})", query, queryVector.length);
        System.out.printf("%-22s %12s   %s%n", "비교 대상", "코사인유사도", "막대");
        System.out.println("-".repeat(66));

        candidates.forEach((label, text) -> {
            float[] v = embeddingModel.embed(text);
            double sim = cosineSimilarity(queryVector, v);
            System.out.printf("%-22s %12.4f   %s%n", label, sim, bar(sim));
        });

        log.info("""
                [관찰 포인트]
                  1) 단어가 완전히 달라도 의미가 가까우면 유사도가 높다  (고양이 vs 강아지)
                  2) 무관한 주제는 확연히 낮다                          (고양이 vs 주식)
                  3) 절대값은 모델마다 다르다 - 중요한 것은 '순위와 격차'
                     -> Section 8에서 similarityThreshold 를 자기 데이터로 캘리브레이션해야 하는 이유
                """);
    }

    /**
     * 코사인 유사도 = (A dot B) / (|A| * |B|)
     */
    static double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    private static String bar(double sim) {
        int n = (int) Math.round(Math.max(0, sim) * 40);
        return "#".repeat(n);
    }
}

/*
text-embedding-3-small
비교 대상                        코사인유사도   막대
------------------------------------------------------------------
강아지                          0.3361   #############
동물                           0.3670   ###############
반려묘를 키우는 법                   0.1387   ######
자동차                          0.2532   ##########
주식 투자 전략                     0.1336   #####

---

text-embedding-ada-002
비교 대상                        코사인유사도   막대
------------------------------------------------------------------
강아지                          0.9103   ####################################
동물                           0.8827   ###################################
반려묘를 키우는 법                   0.7939   ################################
자동차                          0.8313   #################################
주식 투자 전략                     0.7528   ##############################
* */