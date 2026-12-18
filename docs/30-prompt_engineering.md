
# Prompt Engineering

[soyeonnan - Spring AI 프롬프트 엔지니어링](https://velog.io/@soyeonnan/Spring-AI-프롬프트-엔지니어링)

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

## 프롬프트 4요소

1. 역할 (Persona)

"당신은 OO 전문 상담원입니다"

답변의 관점과 전문성 수준 고정 

2. 출력 형식

"불릿 3개, 각 40자 이내"

후처리 가능한 일관 구조 확보 

3. 제약 (하지 말 것)

"추측 금지, 모르면 모른다고"

환각 억제 - 가장 중요한 한 줄 

4. 톤 

"정중한 존댓말, 전문 용어는 풀어서"

서비스 브랜드에 맞는 말투

예시 - 고객센터 봇 "당신은 OO쇼핑 고객센터 상담원입니다. 배송•환불 정책에 근거해서만 답하고, 정 책에 없는 내용은 '상담원 연결을 도와드리겠습니다'로 답하세요. 정중한 존댓말을 사용합니다."

## PromptTemplate

변수 바인딩

왜 템플릿인가 - 구조와 데이터의 분리 JdbcTemplate의 ?, Thymeleaf의 ${}와 유사

```java
PromptTemplate template = new PromptTemplate("""
    당신은 {role}입니다.
    아래 질문에 (format} 형식으로 답하세요.

    질문: {question}
  """);

String answer = chatClient
  .prompt(template.create(Map.of(
    "role", "여행 전문가", 
    "format","번호 목륵 3개",
    "question", question)))
  .call()
  .content();
```

PromptTemplate

- render() -> String 반환: user()/system() 필요
- create() -> Prompt 반환: user()/system() 불필요 

## Prompt 외부 파일 관리

"Prompt는 소스코드"의 물리적 실현

분리하여 생기는 것
1. 프롬프트 수정이 코드 리뷰의 대상이 됨
2. Java 코드와 독립적으로 diff·이력 추적
3. 기획자·도메인 전문가와의 협업 지점 확보 - 운영에서 프롬프트는 코드보다 자주 바뀜

```st
src/main/resources/prompts/system.st

당신은 (service) 상담원입니다.
정책 문서에 근거해서만 답변하고, 근거가 없으면 오른다고 답하세요.
정중한 존댓말을 사용합니다.
```

```java
ChatService.java

@Value("classpath:/prompts/system.st")
private Resource systemResource;

chatClient.prompt()
  .systen(systemResource)
  .user(question)
  .call()
  .content();
```
