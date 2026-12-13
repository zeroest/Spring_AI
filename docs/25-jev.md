
# Jev 의사결정모델

## S10 "JSON 실무 함정"에서 이어지는 이야기

함정  
코드펜스  
\```json 으로 감싸져 파싱 실패

대응 1  
프롬프트로 부탁  
JSON만 달라고 프롱프트에 명시  

대응 2  
entity()  
스키마 지시문 자동 삽입 + 파싱 자동화  

대응 3 NEW  
Jev  
보기 중에서만 선택  
-> 형식 오류 불가  

**12와 3의 차이**

12는 LLM에게 형식을 "부탁" - 대부분 지키지만 보장은 없음
3은 형식이 구조적으로 "보장" - 틀린 보기를 고를 수는 있어도, 없는 값을 만들지는 못함

## Jev ?

TypeSafe AI·2026-09-15 얼리 엑세스 공개  
텍스트 대신 타입이 정해진 결정을 돌려주는 System One 모델

**텍스트가 아니라 "결정"을 반환**
- 입력: 상황(state) + 보기가 정해진 질문
- 출력: 보기 중 하나 + 보정된 확률(confidence)
- 토큰을 하나씩 생성하지 않고 한 번의 병렬 패스로 결정
- 공식 SDK는 Python·TypeScript분 + Java는 REST 직접 호출
- 옛 Typesafe(현 Lightbend, Scalal)와는 다른 회사

**장점**
- 40～200x - 대형 LLM 대비 속도
- 70~500ms - 요청 1건 지연 시간
- $0.042 - 입력 100만 토큰당 가격
- 무료 - 출력 토큰

참고 사이트
- [TypeSafe AI](https://typesafe.ai/blog/introducing-system-one-models-and-jev)
- [JevRun](jevrun.com)
- [Jev Lab](https://openrouter.ai/ko/labs/jev)
- [Jev AI](https://www.jevai.org/ko/playground)

## LLM vs Jev

서술형 vs 객관식

### LLM (GPT) - 서술형

매번 표현이 다름 + 직접 파싱해야 함

```
Q. 이 리뷰의 장르는?

"이 리뷰는 스릴러로 보입니다.
다만 범죄 드라마의 성격도 함께 가지고 있어서 두 장르에 모두 배당한다고 볼 수 있어요..."
```

### Jev - 객관식

보기 밖의 값은 나올 수 없음

```
Q. 장르는? DRAMA | THRILLER | COMEDY ..

{ "cholce": THRILLER',
  "confidence" : 8.91,
  "probabilities": {
    "THRILLER": 0.91,"DRAMA : 0.07, ...} }
```

**Java로 보면 반환 타입의 차이**

`String answer = llm.ask(...)` VS `Genre answer = jev.classify(...)`

"타입이 정해진 결정" = enum처럼 답의 범위가 보장

## 세 가지 질문 타입

**질문 = type + instructions (+ criteria)**

질문 Key는 직접 정하고, 응답의 answers에 같은 key로 돌아옵니다.

- choice (객관식) - 2~255개 보기 중 하나 선택, 반환: choice• probabilities• confidence
- score (점수) - 순서 있는 척도(2~10단계)에 배치, 반환: score (소수 가능)·probabilities·confidence
- noul (O/x) - 예/아니오 명제의 확률(0~1), 반환: noul

## Jev 가 잘하는 일 · 못하는 일

**잘하는 일 - 판단**
- 주어진 글 분류 (장르·의도·카테고리)
- 점수 매기기 (감정·품질·위험도)
- 예/아니오 판정 (스포일러 여부 등)
- 대량·실시간 판단 (빠르고 저렴)

**못하는 일 - 생성·지식**
- 문장·코드 요약 생성
- 세상 지식 조회 ("기생충 감독은?" X)
- 산술·날짜 계산
- 스트리밍·이미지 입력

-> 판단에 필요한 정보가 state에 충분히 들어 있고, 출력 공간을 사전에 정의할 수 있다면 Jev  
-> 새로운 문장·코드·설명·지식을 생성해야 한다면 LLM

## Jev Architecture

1. 사용자 요청 (웹/모바일/클라이언트)

사용자의 질문이나 요청이 어플리케이션으로 들어옴

2. Jev - 결정 레이어 (System One Model)

요청의 의도를 빠르게 판단하여 다음에 사용할 LLM, 도구, 서비스 등을 결정

- 요청 의도 분류 (분류, 라우팅)
- 난이도 판단 (사용할 LLM 선택)
- 도구 선택 (MCP Tool 선택)
- 문서 관련도 판단 (RAG 필터링/재랭킹)
- 등

3. 실행 레이어

Jev의 결정에 따라 적절한 리소스를 호출하여 작업 수행 

- LLM 서비스: GPT, Claude  
  -> 문장 생성, 요약, 질문 답변
- MCP/외부 도구: 웹 검색, 날씨 조회, 계산기, 데이터베이스 등  
  -> 실시간 정보 조회, 외부 시스템 연동, 업무 도구 실행 
- RAG 파이프라인: 문서 검색(Vector Search), 관련 문서 필터링(Jev: Relevant/Irrelevant)  
  Top-K 문서 -> LLM 전달  
  -> 사내 문서 기반 QA, 지식 검색

4. 응답 반환 

실행 결과를 사용자에게 전달 

- 답변 텍스트
- 요약 결과
- 분석 결과(타입 안정적)
- 분류/점수 결과 

## Jev API

[API REFERENCE - ](https://docs.typesafe.ai/api/system-one)

HTTP 요청
```http
POST https://api.typesafe.ai/v1/systemone
Authorization: Bearer $TYPESAFE_API_KEY

{
  "model": "jev-1.13.0",
  "state": "마지막 반전에서 법인이 ... 최고의 스릴러.",
  "questions": {
    "genre": {
      "type": "choice",
      "instructions": "리뷰가 다루는 영화의 장르는?",
      "criteria": { "DRAMA": "...", "THRILLER": "..." }
    },
    "sentiment": { 
      "type": "score", 
      "instructions": "리뷰 작성자의 영화 평가는?",
      "criteria": [ 5단계 ]
    },
    "spoiler": { 
      "type": "noul"
      "instructions": "리뷰가 결말이나 반전을 드러내는가?"
    }
  }
}
```

- model - 기본값 없음 -> 반드시 지정. 임계값을 튜닝했다면 버전 고정 권장
- state - 판단 대상. 문자열 · 객체 · 배열
- questions - key는 직접 정함 -> answers에 같은 key로 돌아옴. 최소 1개

## LLM vs Jev

| 관찰 항목 | LLM · entity() | Jev |
| ------- | -------------- | --- |
| 응답 시간 | 모델/추론 설정에 따라 수백 ms ~ 수십 초+ | TypeSafe 공개 자료 기준 70~500ms |
| 목록 밖 장르 | 가능 -> 파싱 실패 (500) | 불가능 - 항상 보기 안 |
| 확신도 | 없음 (null) | confidence 제공 |
| 반복 일관성 | 흔들림 (temperature 1.2), 생성 설정에 따라 결과 변동 가능 | 확률 기반으로 안정적, 제한된 결정 공간 + 확률 기반 출력 |
| 비용 | 입력 + 출력 과금 | 입력만 과금 |

- Genre enum에는 CRIME이 없음. LLM은 "CRIME"을 낼 수 있고 + 역직렬화 실패(HTTP 500)
- Jev는 반드시 6개 보기 안에서 고름 (THRILLER 또는 DRAMA 예상)
