
# 대화 기억

Advisor = ChatClient 요청/응답을 가로채 가공하는 체인  

요청 전에 무언가를 끼워 넣고(대화 이력, 검색 문서 등), 응답 후에 검사한다  
-> Servlet Filter·AOP와 같은 확장점 패턴

- MessageChatMemoryAdvisor: 대화 이력을 요청에 자동 주입
- QeustionAnswerAdvisor: 검색된 문서를 근거로 주입 (RAG)
- SafeGuardAdvisor / 커스텀: 입출력 검증 (가드레일)

-> Advisor의 사용이 '대화 기억' -> 'RAG' -> '가드레일'까지 연결

## MessageChatMemoryAdvisor

```java
@Configuration
public class ChatConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(10)    // 최근 10개 메시지만 유지
                .build();
    }

    @Bean
    public ChatClient memoryChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
```

-> defaultAdvisors 가 ChatClient로 나가는 모든 요청에 대화 이력이 자동으로 붙는다 

```java
    /*
     * POST /api/chat/kenneth       body: "제 이름 Kenneth입니다"
     * POST /api/chat/kenneth       body: "제 이름이 뭐라고 했죠?" -> 기억?
     */
    @PostMapping("/{conversationId}")
    public String chat(@PathVariable String conversationId,
                       @RequestBody String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
```

### 메모리 윈도우의 트레이드오프

이력만큼 토큰 비용 발생

1. 윈도우 크게 (20+)

- 풍부한 문맥 - 긴 대화도 자연스러움
- 매 요청 토큰 비용·지연 증가
- 컨텍스트 한도 초과 위험

2. 윈도우 작게 (5~10)

- 저비용·빠른 응답
- 오래된 문맥은 소실
- 10 전후로 시작해 서비스 특성에 맞게 조정 

운영 관점 두 가지
- 기본 In-Memory 저장소는 재시작 시 소실 - 운영은 JDBC 등 영속 저장소 고려
- 긴 대화의 요약 압축(Summarization) 같은 고급 전략 고려

## 체감 품질 - TTFT 지표 

총 시간이 아니라 '첫 글자까지의 시간' 이 중요 (사용자의 체감 시간)

- call(): 0 -> 침묵 -> 5.0초에 전체 응답
- stream(): 0 -> 0.5초 첫 토큰 -> 이후 계속 흘러나옴 -> 5.0초 완료 

### TTFT (Time To First Token)

전체 생성이 5초 여도 첫 토큰이 0.5초에 나오면 사용자는 빠르다고 느낌

반대로 3초 침묵은 멈췄나 라는 불안 - 같은 총 시간, 다른 체감
