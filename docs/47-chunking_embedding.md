
# Chunking

## 컨텍스트 윈도우 x 검색 정밀도의 균형

문서를 통째로 넣지 않는 이유 

이유 ① 컨텍스트 윈도우 한계
- 수백 페이지 문서는 프롬프트에 다 못 넣는다
- 넣을 수 있어도 토큰 비용이 질문마다 발생
- "필요한 부분만" 골라 넣어야 경제적

이유 ② 검색 정밀도
- 문서 전체를 벡터 1개로 만들면 의미가 평균화됨
- 여러 주제가 섞여"두루뭉술한 좌표"가 된다
- 작은 단위일수록 질문과의 매칭이 선명

청크가 너무 작으면
- 문맥이 끊겨 반쪽짜리 근거가 된다
- "제3조에 따라…" - 제3조 내용은 다른 청크에

  → 오버랩(overlap)으로 문맥 연결 보완

청크가 너무 크면
- 관련 없는 내용이 함께 딸려와 노이즈 증가
- LLM이 근거에서 답을 찾기 어려워짐

  → 적정 크기는 실험으로 찾는다 (섹션 8)

정답 크기는 없다 → 문서 성격(법령·매뉴얼·FAQ)에 따라 다름


# Embedding

의미를 좌표로 변경 

## Embedding이란
- 텍스트 → 숫자 벡터(예: 1,536차원)로 변환
- "의미가 비슷한 문장은 가까운 좌표"가 되도록 학습된 모델이 변환을 담당
- 거리 계산 = 코사인 유사도 (방향이 비슷할수록 1에 가까움)
- 키워드가 달라도 의미가 같으면 가깝다
  ex) "연차 신청" ≈ "휴가 내는 방법"

※ 1536차원
- 전세계 모든 문맥, 뉘앙스 등 왜곡 없이 담으려면 최소 1536 차원이 필요함
- 2^10 + 2^9 = 1024 + 512 = 1536

### 직관 예시 - 유사도 검색

질의: "고양이"

- vs "강아지" 0.86 높음 - 같은 반려동물 맥락
- vs "동물" 0.79 높음 - 상위 개념
- vs "자동차" 0.21 낮음 - 무관한 의미

※ 수치는 개념 설명용 예시값

<figure>
  <img src="./img/47-visualisation_of_word_embeddings.png" alt="Example visualisation of word embeddings in the three-dimensional space" width="480">
  <figcaption>Example visualisation of word embeddings in the three-dimensional space</figcaption>
</figure>

[An introduction to Natural Language Processing (NLP)](https://www.askyourdata.co/blog/an-introduction-to-natural-language-processing-nlp)

## 한국어 임베딩 모델 선택 기준

한국어 서비스의 검색 품질은 임베딩 모델이 좌우

| | OpenAI text-embedding 계열 | 다국어 오픈소스 (예: multilingual-e5, BGE-M3) |
| --- | --- | --- |
| 한국어 품질 | 상위권— 다국어 학습 포함, 무난한 기본기 | 모델별 편차 큼— 한국어 벤치마크 확인 필수 |
| 운영 방식 | API 호출 (관리 부담 없음) | 직접 호스팅 (GPU/CPU 자원 필요) |
| 비용 구조 | 토큰 종량제— 적재량 많으면 누적 | 인프라 고정비— 대량 적재에 유리 |
| 데이터 위치 | 외부 전송 발생 (컴플라이언스 검토) | 내부 처리 가능— 폐쇄망·금융권 대응 |
| 본 강의 | ✔ 채택— 학습 편의·품질 균형 | 보너스에서 로컬 시나리오 소개 (Ollama 등) |

체크 포인트 3가지:
- ① 한국어 검색 벤치마크 성능 
- ② 데이터가 외부로 나가도 되는가 
- ③ 적재 볼륨 대비 비용 구조
