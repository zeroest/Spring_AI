
# ChatModel 심화

## ChatModel Advenced

### 구조화 응답

LLM 응답을 record·List 등 Java 타입으로 안전하게 매핑 (entity)

### 대화 기억

ChatMemory와 Advisor로 이전 대화를 기억하는 멀티턴 챗봇

### 스트리밍 

Flux와 SSE로 첫 토큰부터 흘려보내는 응답 구현, 체감 품질 높임

## Flux, SSE

### Flux

- Reactor 라이브러리: Java에서 비동기·논블로킹 방식의 리액티브 프로그래밍을 구현하기 위한 라이브러리입
- Reactor의 비동기 데이터 스트림 타입
- Mono<T>: 0~1개의 값이 나중에 도착하는 상자
- FIUX<T>: 0~N개의 값이 시간차를 두고 차례로 흘러오는 파이프

```java
Mono<String> mono = Mono.just("hello");
Flux<String> flux = Flux.just("apple", "banana", "orange");
```

### SSE

- Server-Sent Event: 서버가 클라이언트에게 단방향으로 데이터를 계속 밀어 보내는 HTTP 표준
- 일반 HTTP는 요청 1번-> 응답 1번이지만, SSE는 연결을 열어둔 채 서버가 data 형식의 이벤트를 원하는 만큼 이어서 보냄
- Content-Type: text/event-stream

```java
@GetMapping(value = "/{conversationId}/stream", 
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> stream(@RequestParam String question) {
```

## LLM 응답도 DTO처럼 다루기

### String 반환의 문제
- JSON으로 달라고 부탁해도 형식 보장이 없음
- 필드 누락·이름 변형 파싱 코드가 누더기가 됨
- 컴파일 타임 안전성 제로 - 런타임에야 터짐

### Spring AI - entity()
- 반환 타입(record)을 넘기면 끝 - 한 줄 매핑
- 내부에서 JSON 스키마 지시문을 프롬프트에 자동 삽입
- 응답 파싱·타입 변환까지 자동 (StructuredOutputConverter)

#### 단건 예제

```java
MovieService.java
// 1. 응답 구조를 record로 정의
public record Movie(String title, int year, String director) {}

// 2. entity()에 타입을 넘기면 지시문 삽입 + 파싱까지 자동
Movle movle = ChatCllent.prompt()
    .user("영화 '기생충'의 제목, 개봉연도, 감독을 알려줘")
    .call()
    .entity(Movie.class);

System.out.printin(movie.director()); // "봉준호"
```

**내부에서 벌어지는 일**

entity()는 record 구조로부터 JSON 스키마를 만들어 "이 스키마의 JSON만 출력하라"는 지시문을 프롬프트 뒤에 자동으로 붙이고, 응답을 Jackson으로 역직렬화 -> 수작업으로 했던 일을 자동화 함

#### 다건 예제

```java
MovieService.java
List<Movie> movies = chatClient.prompt()
    .user("봉준호 감독의 대표작 3편을 알려줘")
    .call()
    .entity(new ParameterizedTypeReference,List<Movie>>() {});

movies.forEach(m -> System.out.printin(m.title() + " (" + m.year() + ")"));
```

**왜 List<Movie>.class가 아닌가?**

Java 제네릭은 런타임에 타입 정보가 지워지므로(Type Erasure) List.class만으로는 요소 타입을 알 수 없습니다. Spring의 ParameterizedTypeReference가 제네릭 타입을 보존해 전달합니다 -> RestClient에서도 사용하던 패턴

#### 파싱 장애 

Json 타입이 아닌 Markdown 백틱이 포함된 코드구문으로 응답오는 경우 파싱 오류 발생 

**대응 두 가지**
1. 직접 JSON을 요청할 때는 프롬프트에 "in JSON format without markdown tags"를 명시
2. 가능하면 entity()를 사용 - 지시문 관리와 파싱 방어를 프레임워크에 위임. 잘 되다가 모델 업데이트 후 갑자기 깨지는 것이 이 함정의 무서운 점입니다.


