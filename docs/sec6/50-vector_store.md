
# Vector Store – 벡터를 저장, 가까운 것을 찾는 DB

## 일반 DB와 무엇이 다른가

일반 RDB의 질의
- WHERE title = '연차 규정' - 정확 일치
- LIKE '%연차%' - 문자열 포함
- "의미가 비슷한 행"은 찾을 수 없다

Vector Store의 질의
- "이 벡터와 가장 가까운 K개" - 유사도 검색
- ANN 인덱스(HNSW 등)로 수백만 건에서도 고속
  - Approximate Nearest Neighbor (ANN)  
    -> 근사 최근접 이웃  
    -> 고차원 벡터 공간에서 정확도(Recall)를 약간 양보하는 대신 검색 속도와 확장성을 크게 높여 "충분히 가까운 이웃"을 빠르게 찾는 기법  
  - Hierarchical Navigable Small World (HNSW)  
    -> 고차원 벡터 데이터베이스에서 근사 최근접 이웃(ANN)을 빠르게 찾기 위해 쓰는 다층 그래프 기반 검색 알고리즘  
- 메타데이터 필터와 조합 가능 (부서·날짜 등)


## Spring AI의 VectorStore 인터페이스 

VectorStore 핵심 메서드
- 구현체를 바꿔도 코드가 거의 같다 (추상화의 힘)

```java
public interface VectorStore extends DocumentWriter {
  void add(List<Document> documents); // 적재
  List<Document> similaritySearch(SearchRequest request); // 유사도 검색
}
```

**적재: 미리 수행**

company-policy.txt  
-> TextReader  
-> Document  
-> TokenTextSplitter  
-> Chunks  
-> EmbeddingModel  
-> SimpleVectorStore

**질의: 질문마다 수행**

User Question  
-> similaritySearch()  
-> Top K = 3  
-> Retrieved Documents  
-> Context 생성  
-> [ System Prompt + Retrieved Context + User Question ]  
-> ChatClient  
-> LLM (Large Language Model)  
-> Final Answer

## Vector Store 선택 가이드

### SimpleVectorStore

[학습·프로토타입]

인메모리, 의존성 제로 / 재시작하면 사라짐 / 첫 실습·개념 검증용

### PgVector

[실무 도입 1순위]

PostgreSQL 확장— 기존 RDB 운영 조직에 최적 / 백업·권한·모니터링을 기존 체계 그대로 / 업무 데이터와 벡터를 한 DB에서 조인

### 전용 벡터 DB (Qdrant·Milvus·Pinecone 등)

[대규모·고성능]

수천만 ~ 억 단위 벡터, 고QPS(Queries Per Second) 특화 / 별도 인프라 운영 부담 / "필요해질 때" 이전

## 벡터 검색의 한계 

"일단 동작하는 RAG"(섹션 7)와"품질이 검증된 RAG"(섹션 8)는 다르다— 실무의 승부처는 후자

### 정확 매칭에 약하다

- 제품 코드 "WLS-2024-A7", 오류 코드, 고유명사
- 의미 공간에서는 비슷한 코드들이 뭉쳐 있음  
  → 키워드 검색과의 하이브리드가 해법 (섹션 8)

### Top-K가 항상 최선은 아니다
- "가까운 K개"에 정답이 없을 수도, 노이즈가 섞일 수도
- topK·임계값 튜닝 + Re-ranking으로 정밀도 개선  
  → 측정 없이는 개선 불가— 평가 체계 필요 (섹션 8)
