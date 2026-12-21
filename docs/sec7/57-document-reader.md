
# Document

적재 파이프라인의 공통 단위 -> 텍스트 + 메타데이터, 모든 단계가 이 타입으로 대화

Document 구조 (개념)
```java
Document doc = new Document(
  "제60조(연차 유급휴가) ① 사용자는 1년간 ...", // content
  Map.of(
    "source", "근로기준법.pdf",
    "page", 42,
    "category", "휴가",
    "updated", "2025-11-01"
  ) // metadata
);

// Reader가 만들고 → Splitter가 나누고 → Store가 저장
// 검색 결과도 List<Document>로 돌아온다
```

메타데이터가 하는 일
- 검색 범위 필터링 (부서·카테고리·기간)
- 답변에 출처 표기 - 신뢰·감사 대응
- 문서 갱신 시 선별 삭제·재적재의 키

적재 시점에 넣지 않은 메타데이터는 검색 시점에 쓸 수 없다 - 설계는"나중의 질문"을 고려하여 할것

# DocumentReader

문서 로딩 

TextReader — 텍스트 파일 예시
```java
@Value("classpath:docs/company-policy.txt")
private Resource policyDoc;

public List<Document> loadText() {
  TextReader reader = new TextReader(policyDoc);
  reader.getCustomMetadata()
        .put("source", ”company-policy.txt”);

  return reader.get(); // List<Document>
}

// 파일 1개 = Document 1개 (분할은 다음 단계)
```

PagePdfDocumentReader — PDF
```java
public List<Document> loadPdf(Resource pdf) {
  PagePdfDocumentReader reader =
      new PagePdfDocumentReader(pdf,
          PdfDocumentReaderConfig.builder()
            .withPagesPerDocument(1)
            .build()
      );

  return reader.get();
}

// 페이지 단위 Document + page 메타데이터 자동 부여
// 그 외 형식(docx·pptx 등)은 Tika 리더로 확장
```

Reader 선택 기준:
- TXT/MD → TextReader
- PDF → PagePdfDocumentReader
- 기타 오피스 형식 → TikaDocumentReader
