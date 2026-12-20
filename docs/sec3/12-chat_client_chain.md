
# Chat Client 체인 분석

## Chat Client 주요 프로세스

### 1. prompt()

요청 시작

- 프롬프트 빌드 진입점

### 2. user() / system()

메세지 구성

- 사용자 입력·행동 규칙

### 3. call() / stream()

실행 방식

- call - 동기 호출
- stream - 스트리밍(flux)

### 4. content() / entity()

결과 추출

- 문자열·타입 매핑

