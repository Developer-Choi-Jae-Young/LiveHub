# 동시성 문제 시각화 예제

## 1. ViewCount Race Condition 상세 설명

### 🔴 문제 상황 (개선 전)

```
초기 상태: viewCount = 100

┌─────────────┐                    ┌─────────────┐
│  사용자 A   │                    │  사용자 B   │
│  (입장)     │                    │  (입장)     │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │ T1: SELECT viewCount             │
       │     FROM stream_info             │
       │     WHERE id = 1;                │
       │ → 결과: 100                      │
       │                                  │ T2: SELECT viewCount
       │                                  │     FROM stream_info
       │                                  │     WHERE id = 1;
       │                                  │ → 결과: 100
       │                                  │
       │ T3: 애플리케이션에서             │
       │     100 + 1 = 101 계산           │
       │                                  │ T4: 애플리케이션에서
       │                                  │     100 + 1 = 101 계산
       │                                  │
       │ T5: UPDATE stream_info           │
       │     SET viewCount = 101          │
       │     WHERE id = 1;                │
       │ → DB에 101 저장 ✓                │
       │                                  │
       │                                  │ T6: UPDATE stream_info
       │                                  │     SET viewCount = 101
       │                                  │     WHERE id = 1;
       │                                  │ → DB에 101 저장 ✓
       │                                  │
       ▼                                  ▼

최종 결과: viewCount = 101 ❌
기대 결과: viewCount = 102 
손실된 업데이트: 1명 (사용자 A의 증가가 사용자 B에 의해 덮어씌워짐)
```

### ✅ 해결 방법 (개선 후)

```
초기 상태: viewCount = 100

┌─────────────┐                    ┌─────────────┐
│  사용자 A   │                    │  사용자 B   │
│  (입장)     │                    │  (입장)     │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │ T1: UPDATE stream_info           │
       │     SET viewCount =              │
       │         viewCount + 1            │
       │     WHERE id = 1;                │
       │ → DB가 원자적으로 처리           │
       │ → viewCount: 100 → 101 ✓         │
       │                                  │
       │                                  │ T2: UPDATE stream_info
       │                                  │     SET viewCount =
       │                                  │         viewCount + 1
       │                                  │     WHERE id = 1;
       │                                  │ → DB가 원자적으로 처리
       │                                  │ → viewCount: 101 → 102 ✓
       │                                  │
       ▼                                  ▼

최종 결과: viewCount = 102 ✅
DB 엔진이 내부적으로 순서를 보장하므로 손실 없음!
```

---

## 2. StreamInfo 중복 생성 Race Condition

### 🔴 문제 상황 (개선 전)

```
스트리머가 "방송 시작" 버튼을 실수로 2번 클릭

┌─────────────┐                    ┌─────────────┐
│   요청 1    │                    │   요청 2    │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │ T1: SELECT * FROM users          │
       │     WHERE stream_key = 'key1';   │
       │ → streamInfo: NULL               │
       │                                  │
       │                                  │ T2: SELECT * FROM users
       │                                  │     WHERE stream_key = 'key1';
       │                                  │ → streamInfo: NULL
       │                                  │
       │ T3: if (streamInfo == null) {    │
       │       // NULL이므로 생성!        │
       │     }                            │
       │                                  │
       │                                  │ T4: if (streamInfo == null) {
       │                                  │       // NULL이므로 생성!
       │                                  │     }
       │                                  │
       │ T5: INSERT INTO stream_info      │
       │     VALUES (...);                │
       │ → StreamInfo #1 생성 ✓          │
       │                                  │
       │                                  │ T6: INSERT INTO stream_info
       │                                  │     VALUES (...);
       │                                  │ → StreamInfo #2 생성 ✓
       │                                  │
       ▼                                  ▼

최종 결과: StreamInfo가 2개 생성됨 ❌
→ 데이터 불일치, 어느 것이 실제 방송인지 모호함
```

### ✅ 해결 방법 (Pessimistic Lock)

```
Pessimistic Lock (비관적 락) 적용

┌─────────────┐                    ┌─────────────┐
│   요청 1    │                    │   요청 2    │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │ T1: SELECT * FROM users          │
       │     WHERE stream_key = 'key1'    │
       │     FOR UPDATE; ← 락 획득        │
       │ → streamInfo: NULL               │
       │ → 🔒 Users 레코드 잠금            │
       │                                  │
       │                                  │ T2: SELECT * FROM users
       │                                  │     WHERE stream_key = 'key1'
       │                                  │     FOR UPDATE;
       │                                  │ ⏸️  락 대기... (요청 1이 끝날 때까지)
       │                                  │
       │ T3: if (streamInfo == null) {    │
       │       // NULL이므로 생성          │
       │     }                            │
       │                                  │
       │ T4: INSERT INTO stream_info      │
       │     VALUES (...);                │
       │ → StreamInfo #1 생성 ✓          │
       │                                  │
       │ T5: COMMIT; ← 트랜잭션 종료       │
       │ 🔓 락 해제                        │
       │                                  │
       │                                  │ ✅ 락 획득 (이제 진행 가능)
       │                                  │ → streamInfo: NOT NULL (이미 생성됨)
       │                                  │
       │                                  │ T6: if (streamInfo == null) {
       │                                  │       // 이미 있으므로 건너뜀
       │                                  │     } else {
       │                                  │       // 기존 것 업데이트
       │                                  │     }
       │                                  │
       ▼                                  ▼

최종 결과: StreamInfo가 1개만 생성됨 ✅
→ 두 번째 요청은 이미 생성된 StreamInfo를 사용
```

---

## 3. Lost Update 문제 상세 설명

### Lost Update란?

두 개 이상의 트랜잭션이 동시에 같은 데이터를 읽고 수정할 때, 
나중에 커밋된 트랜잭션이 이전 트랜잭션의 변경을 덮어쓰는 현상

```
┌─────────────────────────────────────────────────────┐
│              Lost Update 시나리오                    │
└─────────────────────────────────────────────────────┘

시간  │ Transaction A      │ Transaction B      │ DB 상태
─────┼────────────────────┼────────────────────┼─────────
T0   │                    │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T1   │ BEGIN              │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T2   │ READ value (100)   │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T3   │                    │ BEGIN              │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T4   │                    │ READ value (100)   │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T5   │ value = 100 + 1    │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T6   │                    │ value = 100 + 1    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T7   │ WRITE value = 101  │                    │ value = 101
─────┼────────────────────┼────────────────────┼─────────
T8   │ COMMIT             │                    │ value = 101
─────┼────────────────────┼────────────────────┼─────────
T9   │                    │ WRITE value = 101  │ value = 101 ❌
─────┼────────────────────┼────────────────────┼─────────
T10  │                    │ COMMIT             │ value = 101
─────┴────────────────────┴────────────────────┴─────────

결과: Transaction A의 변경사항 손실! (100 + 2 = 102여야 하는데 101)
```

### Atomic Update로 해결

```
┌─────────────────────────────────────────────────────┐
│         Atomic Update로 Lost Update 방지             │
└─────────────────────────────────────────────────────┘

시간  │ Transaction A      │ Transaction B      │ DB 상태
─────┼────────────────────┼────────────────────┼─────────
T0   │                    │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T1   │ BEGIN              │                    │ value = 100
─────┼────────────────────┼────────────────────┼─────────
T2   │ UPDATE value =     │                    │ DB가 내부적으로
     │   value + 1        │                    │ Read-Modify-Write를
     │                    │                    │ 원자적으로 처리
─────┼────────────────────┼────────────────────┼─────────
T3   │ COMMIT             │                    │ value = 101 ✓
─────┼────────────────────┼────────────────────┼─────────
T4   │                    │ BEGIN              │ value = 101
─────┼────────────────────┼────────────────────┼─────────
T5   │                    │ UPDATE value =     │ DB가 현재 값(101)을
     │                    │   value + 1        │ 읽고 증가
─────┼────────────────────┼────────────────────┼─────────
T6   │                    │ COMMIT             │ value = 102 ✓
─────┴────────────────────┴────────────────────┴─────────

결과: 두 트랜잭션 모두 정확히 반영됨! (100 + 2 = 102)
```

---

## 4. 실제 사용 예시

### 라이브 스트리밍 시나리오

```
15:00:00 - 방송 시작
  └─ viewCount = 0

15:00:01 - 100명이 동시에 입장
  ├─ 기존 방식: viewCount = 87 ❌ (13명 손실)
  └─ 개선 방식: viewCount = 100 ✅

15:00:05 - 50명 추가 입장, 20명 퇴장
  ├─ 기존 방식: viewCount = 115 ❌ (15명 차이)
  └─ 개선 방식: viewCount = 130 ✅ (100 + 50 - 20)

15:00:10 - 광고 시간, 30명 퇴장
  ├─ 기존 방식: viewCount = 92 ❌ (부정확)
  └─ 개선 방식: viewCount = 100 ✅ (130 - 30)

실시간 시청자 수가 정확해야 하는 이유:
1. 광고비 정산 (시청자 수 기반)
2. 인기 방송 순위 (정확한 시청자 수 필요)
3. 스트리머 통계 (정확한 분석 데이터)
```

---

## 5. 성능 비교

### ViewCount 업데이트 성능

```
기존 방식 (Read-Modify-Write):
┌────────────┐    ┌─────────┐    ┌────────────┐
│ 애플리케이션 │ ─→ │   DB    │ ─→ │ 애플리케이션 │
│            │    │ SELECT  │    │  계산 (+1) │
└────────────┘    └─────────┘    └────────────┘
                       ↓
┌────────────┐    ┌─────────┐
│ 애플리케이션 │ ─→ │   DB    │
│            │    │ UPDATE  │
└────────────┘    └─────────┘

총 시간: 네트워크 왕복 2회 + DB 쿼리 2회 + 계산 시간
예상 시간: ~10-20ms (네트워크 상황에 따라)

개선 방식 (Atomic Update):
┌────────────┐    ┌─────────┐
│ 애플리케이션 │ ─→ │   DB    │
│            │    │ UPDATE  │
└────────────┘    │ value = │
                  │ value+1 │
                  └─────────┘

총 시간: 네트워크 왕복 1회 + DB 쿼리 1회
예상 시간: ~5-10ms (50% 개선)
```

### 대규모 동시 접속 시나리오

```
시나리오: 인기 방송 시작 후 1분간 1000명 동시 입장

기존 방식:
├─ 예상 손실률: 10-30%
├─ 실제 입장: 1000명
├─ 기록된 viewCount: 700-900명 ❌
└─ 문제: 부정확한 통계, 광고비 손실

개선 방식:
├─ 예상 손실률: 0%
├─ 실제 입장: 1000명
├─ 기록된 viewCount: 1000명 ✅
└─ 장점: 정확한 통계, 정확한 광고비 정산
```

---

## 6. 모니터링 방법

### 동시성 문제 감지 쿼리

```sql
-- 1. 현재 락 대기 상황 확인
SELECT 
    r.trx_id AS waiting_trx_id,
    r.trx_mysql_thread_id AS waiting_thread,
    r.trx_query AS waiting_query,
    b.trx_id AS blocking_trx_id,
    b.trx_mysql_thread_id AS blocking_thread,
    b.trx_query AS blocking_query
FROM information_schema.innodb_lock_waits w
JOIN information_schema.innodb_trx b ON b.trx_id = w.blocking_trx_id
JOIN information_schema.innodb_trx r ON r.trx_id = w.requesting_trx_id;

-- 2. ViewCount 정확성 검증 (정기적으로 실행)
SELECT 
    si.id,
    si.view_count AS db_count,
    (SELECT COUNT(*) FROM active_connections WHERE stream_id = si.id) AS actual_count,
    ABS(si.view_count - (SELECT COUNT(*) FROM active_connections WHERE stream_id = si.id)) AS difference
FROM stream_info si
WHERE si.is_live = 'Y'
HAVING difference > 5; -- 5명 이상 차이나면 문제

-- 3. 트랜잭션 대기 시간 확인
SELECT 
    trx_id,
    trx_state,
    trx_started,
    TIMESTAMPDIFF(SECOND, trx_started, NOW()) AS waiting_seconds,
    trx_query
FROM information_schema.innodb_trx
WHERE trx_state = 'LOCK WAIT'
ORDER BY trx_started;
```

---

## 요약

| 문제 유형 | 발생 확률 | 영향도 | 해결 방법 | 성능 영향 |
|----------|---------|--------|-----------|----------|
| ViewCount Race Condition | 높음 | 심각 | Atomic Update | +50% 개선 |
| StreamInfo 중복 생성 | 낮음 | 심각 | Pessimistic Lock | 약간 증가 |
| Lost Update | 높음 | 심각 | Atomic Update | +50% 개선 |

**모든 동시성 문제가 해결되어 안전한 라이브 스트리밍 서비스 운영이 가능합니다!** 🎉
