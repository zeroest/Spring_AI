
# Prompt Engineering

**프롬프트 체계화**

System 프롬프트와 Template으로 프롬프트를 코드처럼 버전 관리

**기법 선택**

Zero/Few-shot·CoT를 과제 성격에 맞게 선택 적용 

**공격 표면 인식**

프롬프트 인젝션을 직접 체험하고 3중 방어의 원리 이해

## 프롬프트

역할 구조 - System · User · Assistant

- System(행동 규칙 · 정체성): 개발자가 통제 - 페르소나 · 형식 · 제약을 고정
- User(사용자 입력): 최종 사용자의 질문 - 신뢰할 수 없는 입력(인제션 복선)
- Assistant(모델의 응답): 이전 응답 이력 - Few-shot 예시 채널로도 활용

```java
chatClient.prompt()
    .system("당신은 Spring 전문가입니다. 코드 예시와 함께 한국어로 답하세요.")
    .user(question) // 사용자 입력은 user 채널로만 
    .call()
    .content();
```

> 퓨샷(Few-shot)은 AI에게 적은 수의 예시(보통 2~5개)를 먼저 보여줘서 원하는 패턴이나 형식을 파악하고 새 작업에 적용하게 하는 방식

