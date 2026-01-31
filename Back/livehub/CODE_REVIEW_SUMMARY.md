# 코드 리뷰 및 수정 사항 요약

## 수정 완료된 항목

### 1. 보안 개선 ✅

#### 1.1 Cookie 보안 강화
**위치**: 
- `src/main/java/org/example/livehub/filter/JwtAuthenticationFilter.java`
- `src/main/java/org/example/livehub/filter/JwtAuthorizationFilter.java`
- `src/main/java/org/example/livehub/util/CookieUtil.java` (신규)

**문제점**: Cookie에 보안 속성이 없어서 XSS, CSRF 공격에 취약했습니다.

**수정 내용**:
- `HttpOnly` 속성 추가: JavaScript로 접근 불가
- `Secure` 속성 추가: HTTPS에서만 전송
- `SameSite=Strict` 속성 추가: CSRF 공격 방지
- `CookieUtil` 유틸리티 클래스 생성으로 일관된 쿠키 생성

**이유**: 
- 토큰 탈취 위험 감소
- 크로스 사이트 요청 위조 방지
- 보안 표준 준수

---

#### 1.2 JWT Secret Key 환경 변수화 권장
**위치**: 
- `src/main/resources/application-example.properties` (신규)
- `SECURITY.md` (신규)

**문제점**: JWT Secret이 `application.properties`에 하드코딩되어 있어서 보안 위험이 높습니다.

**수정 내용**:
- `application-example.properties` 생성 (예제 파일)
- 환경 변수 사용 방법 문서화
- 보안 가이드라인 작성

**권장 사항**:
```properties
spring.jwt.secret=${JWT_SECRET}
```

**이유**:
- Secret Key 노출 방지
- 환경별 다른 키 사용 가능
- 보안 베스트 프랙티스 준수

---

### 2. 로깅 개선 ✅

#### 2.1 System.out.println 제거 및 로깅 추가
**위치**: 
- `src/main/java/org/example/livehub/service/JwtService.java`
- `src/main/java/org/example/livehub/service/SseService.java`

**문제점**: 
- `System.out.println` 사용으로 로그 관리 불가
- `printStackTrace()` 사용으로 스택 트레이스만 출력

**수정 내용**:
- `@Slf4j` 어노테이션 추가
- `log.debug()`, `log.error()`, `log.warn()` 사용
- 구조화된 로깅으로 변경

**이유**:
- 프로덕션 환경에서 로그 레벨 조정 가능
- 로그 집계 및 분석 가능
- 디버깅 효율성 향상

---

### 3. 예외 처리 개선 ✅

#### 3.1 커스텀 예외 클래스 생성
**위치**: 
- `src/main/java/org/example/livehub/exception/UserNotFoundException.java` (신규)
- `src/main/java/org/example/livehub/exception/StreamInfoNotFoundException.java` (신규)
- `src/main/java/org/example/livehub/exception/GlobalExceptionHandler.java` (신규)

**문제점**: 
- 모든 곳에서 `RuntimeException` 사용
- 구체적인 에러 타입 구분 불가
- 에러 메시지 일관성 없음

**수정 내용**:
- `UserNotFoundException` 생성
- `StreamInfoNotFoundException` 생성
- `GlobalExceptionHandler`로 중앙 집중식 예외 처리
- HTTP 상태 코드와 에러 메시지 표준화

**적용 위치**:
- `StreamInfoService.save()`
- `StreamInfoService.selectStreamInfoView()`
- `StreamInfoService.liveOff()`
- `StreamInfoService.incrementViewCount()`
- `StreamInfoService.decrementViewCount()`

**이유**:
- 예외 타입별 적절한 처리 가능
- API 응답의 일관성 향상
- 클라이언트 에러 처리 용이

---

### 4. 코드 품질 개선 ✅

#### 4.1 불필요한 코드 제거
**위치**: `src/main/java/org/example/livehub/service/StreamInfoService.java`

**문제점**: 
- `returnValue` 변수를 사용한 불필요한 패턴
- null 체크 후 예외가 발생하는 모순된 로직

**수정 내용**:
```java
// Before
public boolean save(String streamKey) {
    boolean returnValue = false;
    Users userEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, "N")
        .orElseThrow(...);
    // ... 로직 ...
    returnValue = true;
    return returnValue;
}

// After
public void save(String streamKey) {
    Users userEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, "N")
        .orElseThrow(...);
    // ... 로직 ...
}
```

**이유**:
- 코드 간결성 향상
- 불필요한 변수 제거
- 가독성 개선

---

#### 4.2 SSE 버그 수정
**위치**: `src/main/java/org/example/livehub/service/SseService.java`

**문제점**: 
- `sseEmitters.put((long)userEntity.getId(), sseEmitter)` 로 Long으로 저장
- `sseEmitter.onCompletion(() -> sseEmitters.remove(userId))` 로 String으로 제거 시도
- 타입 불일치로 정상적인 제거 불가

**수정 내용**:
```java
// Before
SseController.sseEmitters.put((long)userEntity.getId(), sseEmitter);
sseEmitter.onCompletion(() -> SseController.sseEmitters.remove(userId));

// After
Long userIdLong = Long.valueOf(userEntity.getId());
SseController.sseEmitters.put(userIdLong, sseEmitter);
sseEmitter.onCompletion(() -> SseController.sseEmitters.remove(userIdLong));
```

**이유**:
- Map의 키 타입 일관성 유지
- 메모리 누수 방지
- SSE 연결 종료 시 정상적인 리소스 해제

---

### 5. 성능 개선 ✅

#### 5.1 데이터베이스 인덱스 추가
**위치**: 
- `src/main/java/org/example/livehub/entity/Users.java`
- `src/main/java/org/example/livehub/entity/StreamInfo.java`

**문제점**: 자주 조회되는 컬럼에 인덱스가 없어서 Full Table Scan 발생

**수정 내용**:

**Users 테이블**:
```java
@Table(name = "users", indexes = {
    @Index(name = "idx_user_id", columnList = "userId"),
    @Index(name = "idx_stream_key", columnList = "streamKey"),
    @Index(name = "idx_is_del", columnList = "isDel")
})
```

**StreamInfo 테이블**:
```java
@Table(name = "stream_info", indexes = {
    @Index(name = "idx_is_live", columnList = "isLive"),
    @Index(name = "idx_view_count", columnList = "viewCount")
})
```

**이유**:
- WHERE 절에서 자주 사용되는 컬럼 인덱싱
- 조회 성능 대폭 향상
- ORDER BY 성능 개선 (viewCount)

---

## 추가 권장 사항

### 1. 환경 변수 설정 (긴급) 🔴
```bash
export JWT_SECRET="강력한_랜덤_키"
export DB_PASSWORD="안전한_비밀번호"
```

### 2. HTTPS 설정 (긴급) 🔴
- 프로덕션 환경에서는 반드시 HTTPS 사용
- SSL 인증서 적용 필요

### 3. CORS 설정 검토 (중요) 🟡
- 특정 origin만 허용하도록 수정 필요

### 4. Rate Limiting 구현 (권장) 🟡
- API 요청 제한 설정
- DDoS 방지

### 5. 파일 업로드 검증 강화 (권장) 🟡
- 파일 타입 화이트리스트 적용
- 파일 내용 검증 추가

---

## 테스트 필요 항목

1. ✅ JWT 토큰 생성 및 검증
2. ✅ Cookie 보안 속성 확인
3. ✅ SSE 연결 및 종료 테스트
4. ✅ 예외 처리 시나리오 테스트
5. ⚠️ 데이터베이스 인덱스 성능 테스트 (배포 후)

---

## 파일 변경 목록

### 수정된 파일:
1. `src/main/java/org/example/livehub/service/JwtService.java`
2. `src/main/java/org/example/livehub/service/SseService.java`
3. `src/main/java/org/example/livehub/service/StreamInfoService.java`
4. `src/main/java/org/example/livehub/filter/JwtAuthenticationFilter.java`
5. `src/main/java/org/example/livehub/filter/JwtAuthorizationFilter.java`
6. `src/main/java/org/example/livehub/entity/Users.java`
7. `src/main/java/org/example/livehub/entity/StreamInfo.java`

### 신규 생성된 파일:
1. `src/main/java/org/example/livehub/exception/UserNotFoundException.java`
2. `src/main/java/org/example/livehub/exception/StreamInfoNotFoundException.java`
3. `src/main/java/org/example/livehub/exception/GlobalExceptionHandler.java`
4. `src/main/java/org/example/livehub/util/CookieUtil.java`
5. `src/main/resources/application-example.properties`
6. `SECURITY.md`
7. `CODE_REVIEW_SUMMARY.md`
