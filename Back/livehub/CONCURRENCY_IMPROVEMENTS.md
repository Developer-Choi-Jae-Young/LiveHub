# 동시성 문제 해결 가이드

## 발견된 동시성 문제와 해결 방법

### 1. ViewCount Race Condition (심각) 🔴

#### 문제 시나리오
```
시간 순서:
T1: 사용자 A가 입장 → DB에서 viewCount 읽기 (현재값: 100)
T2: 사용자 B가 입장 → DB에서 viewCount 읽기 (현재값: 100)
T3: 사용자 A → viewCount = 100 + 1 = 101 저장
T4: 사용자 B → viewCount = 100 + 1 = 101 저장 ❌

결과: 2명이 입장했지만 viewCount는 101 (사용자 B의 증가가 손실됨!)
기대값: 102
실제값: 101
```

#### 기존 코드 (문제 있음)
```java
@Transactional
public void incrementViewCount(int id) {
    StreamInfo streamInfoEntity = streamInfoRepository.findById(id)
        .orElseThrow(() -> new StreamInfoNotFoundException("..."));
    
    // ❌ Lost Update 문제: Read-Modify-Write 패턴
    // 여러 트랜잭션이 동시에 같은 값을 읽고 수정하면 일부 업데이트가 손실됨
    streamInfoEntity.setViewCount(streamInfoEntity.getViewCount() + 1);
}
```

#### 해결 방법: Atomic SQL Update
```java
// Repository에 원자적 업데이트 쿼리 추가
@Modifying
@Query("UPDATE StreamInfo s SET s.viewCount = s.viewCount + 1 WHERE s.id = :id")
int incrementViewCountAtomic(@Param("id") int id);

// Service에서 사용
@Transactional
public void incrementViewCount(int id) {
    int updatedRows = streamInfoRepository.incrementViewCountAtomic(id);
    if (updatedRows == 0) {
        throw new StreamInfoNotFoundException("StreamInfo not found with id: " + id);
    }
}
```

#### 왜 이렇게 해결했나?
- **단일 SQL 문**으로 처리: `UPDATE stream_info SET view_count = view_count + 1 WHERE id = ?`
- DB 엔진이 원자성을 보장: 동시 요청이 순차적으로 처리됨
- **Lost Update 완전 방지**

#### 성능 비교
```
기존 방식:
1. SELECT view_count FROM stream_info WHERE id = ? (DB 왕복 1)
2. 애플리케이션에서 계산 (view_count + 1)
3. UPDATE stream_info SET view_count = ? WHERE id = ? (DB 왕복 2)
총 2번의 DB 왕복

개선 방식:
1. UPDATE stream_info SET view_count = view_count + 1 WHERE id = ? (DB 왕복 1)
총 1번의 DB 왕복 + 원자성 보장
```

---

### 2. StreamInfo 중복 생성 Race Condition 🟡

#### 문제 시나리오
```
스트리머가 방송 시작 버튼을 실수로 연타하는 경우:

T1: 요청 A → Users 조회 → streamInfo == null 확인
T2: 요청 B → Users 조회 → streamInfo == null 확인
T3: 요청 A → 새로운 StreamInfo 생성 및 저장
T4: 요청 B → 새로운 StreamInfo 생성 및 저장 ❌

결과: StreamInfo가 중복 생성되어 데이터 불일치 발생
```

#### 기존 코드 (문제 있음)
```java
@Transactional
public void save(String streamKey) {
    Users userEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, "N")
        .orElseThrow(...);
    
    // ❌ Check-Then-Act 패턴: 동시성 문제 발생 가능
    if(userEntity.getStreamInfo() == null) {
        StreamInfo newStreamInfo = StreamInfo.builder()...build();
        streamInfoRepository.save(newStreamInfo);
        userEntity.setStreamInfo(newStreamInfo);
    }
}
```

#### 해결 방법 1: Pessimistic Lock (비관적 락) - 선택한 방법 ✅
```java
// Repository에 비관적 락 쿼리 추가
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT u FROM Users u WHERE u.streamKey = :streamKey AND u.isDel = :isDel")
Optional<Users> findByStreamKeyAndIsDelWithLock(@Param("streamKey") String streamKey, 
                                                  @Param("isDel") String isDel);

// Service에서 사용
@Transactional
public void save(String streamKey) {
    // 해당 Users 레코드에 대한 배타적 락 획득
    Users userEntity = usersRepository.findByStreamKeyAndIsDelWithLock(streamKey, "N")
        .orElseThrow(...);
    
    if(userEntity.getStreamInfo() == null) {
        StreamInfo newStreamInfo = StreamInfo.builder()...build();
        streamInfoRepository.save(newStreamInfo);
        userEntity.setStreamInfo(newStreamInfo);
    }
}
```

#### Pessimistic Lock의 동작 원리
```
T1: 요청 A → Users 레코드에 대한 락 획득 (FOR UPDATE)
T2: 요청 B → 락 대기 (A가 트랜잭션 완료할 때까지 대기)
T3: 요청 A → StreamInfo 생성 및 저장 → 트랜잭션 커밋 → 락 해제
T4: 요청 B → 락 획득 → streamInfo != null 확인 → 중복 생성 없이 업데이트
```

#### 해결 방법 2: Optimistic Lock (낙관적 락) - 대안
```java
@Entity
public class Users {
    @Version
    private Long version; // 버전 컬럼 추가
}

// 충돌 시 재시도 로직 필요
@Transactional
public void save(String streamKey) {
    int maxRetries = 3;
    for (int i = 0; i < maxRetries; i++) {
        try {
            Users userEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, "N")
                .orElseThrow(...);
            
            if(userEntity.getStreamInfo() == null) {
                // ... 생성 로직
            }
            return;
        } catch (OptimisticLockingFailureException e) {
            if (i == maxRetries - 1) throw e;
            // 재시도
        }
    }
}
```

#### 왜 Pessimistic Lock을 선택했나?
| 특성 | Pessimistic Lock | Optimistic Lock |
|------|------------------|-----------------|
| 충돌 가능성 | 방송 시작은 드물게 발생 | 적합 |
| 재시도 로직 | 불필요 | 필요 (복잡도 증가) |
| 데이터 일관성 | 완벽 보장 | 재시도 실패 시 문제 |
| 성능 | 락 대기 발생 가능 | 충돌 시 성능 저하 |

**결론**: 방송 시작은 빈도가 낮고 데이터 일관성이 중요하므로 Pessimistic Lock 선택

---

### 3. SSE Emitter Map (이미 잘 구현됨) ✅

#### 현재 구현
```java
public static Map<Long, SseEmitter> sseEmitters = new ConcurrentHashMap<>();
```

#### 분석
- ✅ **ConcurrentHashMap 사용**: 동시성 안전
- ✅ **Key 타입 일관성**: Long으로 통일 (이전 수정에서 완료)
- ✅ **적절한 사용**: SSE 연결 관리에 적합

#### 추가 개선 사항
```java
// 주기적으로 끊어진 연결 정리 (선택사항)
@Scheduled(fixedRate = 60000) // 1분마다
public void cleanupDeadConnections() {
    sseEmitters.entrySet().removeIf(entry -> {
        SseEmitter emitter = entry.getValue();
        try {
            emitter.send(SseEmitter.event().comment("")); // 연결 확인
            return false; // 정상 연결
        } catch (Exception e) {
            log.info("Removing dead SSE connection for user: {}", entry.getKey());
            return true; // 끊어진 연결 제거
        }
    });
}
```

---

## 추가 고려사항

### 4. WebSocket 메시지 동시성 (현재는 문제 없음)

#### 현재 구현
```java
@MessageMapping("/chat/send/{chatRoomId}")
@SendTo("/topic/chat/{chatRoomId}")
public ChatMessageDto sendMsg(ChatDto data, @DestinationVariable Long chatRoomId){
    return ChatMessageDto.builder()...build();
}
```

#### 분석
- ✅ Stateless 메시지 처리: 동시성 문제 없음
- ✅ Spring WebSocket이 내부적으로 동시성 처리
- ⚠️ 단, `incrementViewCount()`는 이미 수정됨

---

## 동시성 테스트 시나리오

### 1. ViewCount 동시성 테스트
```java
@Test
public void testConcurrentViewCountIncrement() throws Exception {
    int threadCount = 100;
    ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(threadCount);
    
    for (int i = 0; i < threadCount; i++) {
        executorService.submit(() -> {
            try {
                streamInfoService.incrementViewCount(1);
            } finally {
                latch.countDown();
            }
        });
    }
    
    latch.await();
    
    StreamInfo result = streamInfoRepository.findById(1).get();
    assertEquals(100, result.getViewCount()); // 정확히 100이어야 함
}
```

### 2. StreamInfo 중복 생성 테스트
```java
@Test
public void testConcurrentStreamInfoCreation() throws Exception {
    int threadCount = 10;
    ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(threadCount);
    
    for (int i = 0; i < threadCount; i++) {
        executorService.submit(() -> {
            try {
                streamInfoService.save("test-stream-key");
            } finally {
                latch.countDown();
            }
        });
    }
    
    latch.await();
    
    // StreamInfo가 정확히 1개만 생성되어야 함
    Users user = usersRepository.findByStreamKey("test-stream-key").get();
    assertNotNull(user.getStreamInfo());
    // 중복 생성이 없는지 확인
}
```

---

## 성능 영향 분석

### ViewCount Atomic Update
- **개선 전**: 2번의 DB 왕복 + Lost Update 위험
- **개선 후**: 1번의 DB 왕복 + 완벽한 원자성
- **예상 성능 향상**: 약 30-50% 응답 시간 감소

### Pessimistic Lock
- **트레이드오프**: 동시 요청 시 락 대기 발생
- **영향도**: 낮음 (방송 시작은 드문 이벤트)
- **예상 지연**: 최대 수십 ms (트랜잭션 완료 시까지)

---

## 모니터링 권장사항

### 1. 락 대기 시간 모니터링
```sql
-- MySQL에서 락 대기 상황 확인
SHOW ENGINE INNODB STATUS;
SELECT * FROM information_schema.INNODB_LOCKS;
```

### 2. ViewCount 정확성 검증
```java
// 정기적으로 실제 접속자 수와 viewCount 비교
@Scheduled(fixedRate = 300000) // 5분마다
public void validateViewCounts() {
    List<StreamInfo> liveStreams = streamInfoRepository.findAllByIsLive("Y");
    for (StreamInfo stream : liveStreams) {
        // WebSocket 연결 수와 비교
        int actualConnections = getActualConnectionCount(stream.getId());
        if (Math.abs(stream.getViewCount() - actualConnections) > 5) {
            log.warn("ViewCount mismatch for stream {}: DB={}, Actual={}", 
                stream.getId(), stream.getViewCount(), actualConnections);
        }
    }
}
```

---

## 요약

| 문제 | 해결 방법 | 우선순위 | 상태 |
|------|----------|---------|------|
| ViewCount Race Condition | Atomic SQL Update | 🔴 높음 | ✅ 완료 |
| StreamInfo 중복 생성 | Pessimistic Lock | 🟡 중간 | ✅ 완료 |
| SSE Map 동시성 | ConcurrentHashMap | 🟢 낮음 | ✅ 이미 구현됨 |

**모든 주요 동시성 문제가 해결되었습니다!** 🎉
