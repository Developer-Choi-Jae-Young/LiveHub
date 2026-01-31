# 보안 가이드

## 중요 보안 설정

### 1. JWT Secret Key 설정

**현재 문제점**: JWT Secret이 `application.properties`에 하드코딩되어 있어 보안 위험이 있습니다.

**권장 사항**:
- 환경 변수를 사용하여 JWT Secret을 설정하세요
- 강력한 랜덤 키를 생성하세요

```bash
# 강력한 Secret Key 생성
openssl rand -base64 64
```

**환경 변수 설정 예시**:
```bash
# Linux/Mac
export JWT_SECRET="여기에_생성된_강력한_키를_입력하세요"

# Windows
set JWT_SECRET=여기에_생성된_강력한_키를_입력하세요
```

**application.properties 수정**:
```properties
spring.jwt.secret=${JWT_SECRET}
```

### 2. Database Credentials

**현재 문제점**: 데이터베이스 비밀번호가 설정 파일에 노출되어 있습니다.

**권장 사항**:
```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/livehub}
spring.datasource.username=${DB_USERNAME:liveuser}
spring.datasource.password=${DB_PASSWORD}
```

### 3. HTTPS/SSL 설정

**현재 구현**: Cookie에 Secure 플래그가 추가되었습니다.

**프로덕션 배포 시 필수**:
- HTTPS를 반드시 사용하세요
- SSL 인증서를 적용하세요
- HTTP는 HTTPS로 리다이렉트하세요

### 4. CORS 설정

현재 CORS 설정을 확인하고 프로덕션 환경에서는 특정 origin만 허용하세요.

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins("https://your-frontend-domain.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowCredentials(true);
    }
}
```

### 5. 파일 업로드 보안

**권장 사항**:
- 파일 타입 검증 추가
- 파일 크기 제한 확인 (현재 50MB)
- 바이러스 스캔 적용 고려
- 업로드된 파일은 애플리케이션 외부 경로에 저장

### 6. Rate Limiting

DDoS 공격 방지를 위해 Rate Limiting을 구현하세요:
- Spring Security의 RateLimiter 사용
- API Gateway 레벨에서 제한 설정

### 7. SQL Injection 방지

**현재 상태**: JPA/QueryDSL 사용으로 기본적으로 방지됨
- ✅ Parameterized queries 사용
- ✅ 직접 SQL 문자열 조합 없음

## 체크리스트

프로덕션 배포 전:

- [ ] JWT Secret을 환경 변수로 변경
- [ ] DB 비밀번호를 환경 변수로 변경
- [ ] HTTPS/SSL 인증서 적용
- [ ] CORS origin을 프로덕션 도메인으로 제한
- [ ] Rate Limiting 구현
- [ ] 로그 레벨 확인 (프로덕션에서는 DEBUG 비활성화)
- [ ] 에러 메시지에서 민감한 정보 제거
- [ ] 파일 업로드 검증 강화
