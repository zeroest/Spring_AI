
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

## PG Vector

docker-compose.yml

```yml
services:
  pgvector:
    image: pgvector/pgvector:pg16
    container_name: rag-pgvector
    environment:
      POSTGRES_USER: rag
      POSTGRES_PASSWORD: ragpass
      POSTGRES_DB: ragdb
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
volumes:
  pgdata:

# 기동: docker compose up -d

# 확인: docker exec -it rag-pgvector psql -U rag -d ragdb
# select datname from pg_database;
```

- 공식 pgvector 이미지 사용— 확장이 내장된 PostgreSQL 16
- 볼륨 마운트로 컨테이너 재시작에도 데이터 유지
- Spring AI가 시작 시 vector 확장·테이블을 자동 초기화 (설정으로 제어)
- 로컬 5432 충돌 시 좌측 포트만 변경 (예: 15432:5432)

## Spring Setup

### 의존성 추가

spring-ai-starter-vector-store-pgvector

build.gradle

```gradle
dependencies {
  implementation 'org.springframework.ai:spring-ai-starter-model-openai'
  implementation 'org.springframework.ai:spring-ai-starter-vector-store-pgvector'
  implementation 'org.springframework.ai:spring-ai-pdf-document-reader'
}
```

### application.yml

dimensions != 모델 차원 이면  
적재 시 오류 -> 모델 변경 시 반드시 함께 수정

```yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ragdb
    username: rag
    password: ragpass
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        model: gpt-4o-mini
        temperature: 0.2
      embedding:
        model: text-embedding-3-small
    vectorstore:
      pgvector:
        initialize-schema: true # 시작 시 자동 초기화 
        dimensions: 1536 # 임베딩 차원과 일치
        index-type: HNSW
        distance-type: COSINE_DISTANCE
```
