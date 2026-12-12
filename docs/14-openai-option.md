
# Open AI Option

## Options

```yml
spring:
  ai:
    openai:
      api-key: ${OPEN_AI_KEY}
      chat:
        model: gpt-4o-mini
        temperature: 0.7
        max-tokens: 500
```

### model

품질·비용 티어 선택

### temperature

- 0=일관·결정적 (분류·추출·사실 응답에 적합)
- 1이상=창의·다양 (브레인스토밍·창작에 적합)

설정 가능값: 0.0 ~ 2.0 

판단·분류·데이터 추출은 0에 가깝게, 콘텐츠 생성은 0.7~1.0 과 같이 API별로 다르게 가져가는것이 실무 패턴 

### max-tokens

응답 길이·비용 상한

## 런타임 오버라이드

yml은 기본값 설정  

요청별로 `.options(ChatOptions.builder().temperature(0.0).build())`로 덮어쓸 수 있다


