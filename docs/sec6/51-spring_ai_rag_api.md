
# Spring AI의 RAG 구성

## Spring AI 주요 클래스

**Document**

텍스트 + 메타데이터를 담는 문서 단위 모델  
적재·검색의 공통 단위

-> **DocumentReader**

TextReader · PagePdfDocumentReader(Tika) 등  
파일 → Document 리스트

-> **TextSplitter**

TokenTextSplitter — 토큰 기준 청킹  
Document → 청크 Document들

-> **EmbeddingModel**

텍스트 → 벡터 변환 (자동 구성으로 주입)  
적재·질의 양쪽에서 사용

-> **VectorStore**

add() / similaritySearch() - pgvector 구현체  
벡터 저장·검색

-> **QuestionAnswerAdvisor**

검색 → 프롬프트 주입 → 생성을 한 번에  
RAG를 Advisor 한 줄로 묶어줌(1.0 GA)
