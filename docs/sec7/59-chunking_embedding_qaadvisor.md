
# Architecture

## 적재 API와 질의 API

### 적재 흐름 

POST /api/rag/ingest

문서 파일 (PDF·TXT)  
-> Document Reader  
-> Token Text Splitter  
-> Embedding Model  
-> PgVector Store  

실습 데이터: 예) 근로기준법 등 공개 문서 (저작권·개인정보 이슈 없는 안전한 학습 데이터)

### 질의 흐름

GET /api/rag/ask?q=...

User Question  
-> Chat Client  
-> Question Answer Advisor  
-> PgVector Store  
-> LLM Answer

## Chunking - TokenTextSplitter

토큰 기준 분할 + 오버랩

IngestionService.java — 청킹
```java
TokenTextSplitter splitter = TokenTextSplitter.builder()
    .withChunkSize(500) // defaultChunkSize (토큰)
    .withMinChunkSizeChars(100) // minChunkSizeChars
    .withMinChunkLengthToEmbed(5) // minChunkLengthToEmbed
    .withMaxNumChunks(10000) // maxNumChunks
    .withKeepSeparator(true) // keepSeparator
    .build();

List<Document> chunks = splitter.apply(documents);

log.info("원본 {}건 → 청크 {}건", documents.size(), chunks.size());
// 메타데이터는 청크에 자동 승계된다
```

왜"토큰" 기준인가
- 임베딩 모델·LLM의 처리 단위가 토큰
- 글자 수 기준은 한국어에서 토큰량 예측이 어긋남 (한국어는 토큰 소비율↑, 섹션 5 참고)
- 시작값 가이드: 500 토큰 내외에서 시작 → 섹션 8에서 실습으로 조정

## Embedding -> 저장 -> 유사도 검색

add() 한 번으로 Embedding과 저장이 함께 처리

적재 완성
```java
@Service
public class IngestionService {
  private final VectorStore vectorStore;

  public int ingest(Resource file) {
    var docs = load(file); // Reader
    var chunks = split(docs); // Splitter

    vectorStore.add(chunks);
    // ↑ 내부에서 EmbeddingModel 호출 후 저장

    return chunks.size();
  }
}
```

검색이 되는지 먼저 확인 -> /search
```java
List<Document> results = vectorStore
  .similaritySearch(SearchRequest.builder()
      .query("연차는 며칠까지 쓸 수 있나요?")
      .topK(3)
      .build());

results.forEach(d -> log.info("{} | {}",
d.getMetadata().get("source"),
d.getText().substring(0, 80)));

// LLM 없이 검색만 - 적재 품질을 눈으로 검증
// [Week 0] SearchRequest 빌더 시그니처 확인
```

습관: RAG가 이상하면 "검색부터" 본다 - similaritySearch 결과가 곧 LLM이 받는 근거의 전부

## QuestionAnswerAdvisor

RAG 질의응답 완성: Advisor로 검색 -> 주입 -> 생성

RagController.java
```java
@RestController
public class RagController {
  private final ChatClient chatClient;

  public RagController(ChatClient.Builder builder,
                       VectorStore vectorStore) {
    this.chatClient = builder
        .defaultAdvisors(
            QuestionAnswerAdvisor.builder(vectorStore)
              .searchRequest(SearchRequest.builder()
                  .topK(4).build())
              .build())
        .build();
  }

  @GetMapping("/api/rag/ask")
  public String ask(@RequestParam String q) {
    return chatClient.prompt()
                     .user(q)
                     .call()
                     .content();
  }
}
```

## 실습

Q&A 서비스 완성: 적재 -> 검색 확인 -> 질의 응답, 3단계 시나리오

### STEP 1 — 적재
근로기준법 문서 ingest 실행 → "원본 N건 → 청크 M건" 로그 확인

### STEP 2 — 검색 검증
similaritySearch로"연차", "해고 예고", "주휴수당" 3개 질의 → 근거 적합성 육안 확인

### STEP 3 — 질의응답
/api/rag/ask?q=연차는 며칠? → 답변과 근거의 일치 확인, RAG 없는 응답과 비교

비교: 같은 질문을 RAG 없는 ChatClient에 - "일반적인 이야기" vs "조항을 인용한 답"의 차이를 체감

## 트러블 슈팅 가이드

| 증상 | 원인 | 해결 |
| --- | --- | --- |
|적재 시 dimension mismatch 오류 | yml의 dimensions ≠ 임베딩 모델 출력 차원 | 모델 차원 확인 후 일치시키고 테이블 재생성 |
|검색 결과가 항상 0건 | 적재 실패(스캔 PDF 등)로 빈 텍스트 저장 | 청크 로그·DB 건수 확인, 추출 텍스트 길이 검증 추가 |
| 엉뚱한 근거가 검색됨 | 청크가 너무 크거나 문서 노이즈 포함 | 청크 크기 조정(섹션 8), 전처리 클리닝 |
| 답변이 "문서에 없다"만 반복 | topK가 작거나 임계값이 과도하게 높음 | topK 상향, threshold 완화 후 재실험 |
| 비용 급증 | 재적재 반복으로 임베딩 호출 과다 | 적재 멱등성 설계 - 변경 문서만 재적재 |