# 보안 개선 사항

## 1. JWT Secret Key 환경 변수화

**문제점**: `application.properties`에 JWT Secret이 하드코딩되어 있어 보안에 취약합니다.

**해결 방법**:

### 개발 환경
`.env` 파일을 프로젝트 루트에 생성하고 다음을 추가하세요:
```properties
JWT_SECRET=your-very-long-and-secure-secret-key-here-at-least-256-bits
```

`.gitignore`에 `.env` 파일을 추가하여 Git에 커밋되지 않도록 하세요:
```
.env
```

### 프로덕션 환경
환경 변수로 설정:
```bash
export JWT_SECRET=your-production-secret-key
```

또는 Docker/Kubernetes에서 Secret으로 관리하세요.

### application.properties 수정
```properties
spring.jwt.secret=${JWT_SECRET:default-secret-for-development-only}
```

## 2. 데이터베이스 자격 증명 보안

**문제점**: 데이터베이스 비밀번호가 평문으로 저장되어 있습니다.

**해결 방법**:
```properties
spring.datasource.username=${DB_USERNAME:liveuser}
spring.datasource.password=${DB_PASSWORD:livepass}
```

## 3. 권장 보안 설정

### HTTPS 강제 사용 (프로덕션)
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
```

### CORS 설정 검토
`SecurityConfig`에서 CORS 설정을 환경별로 분리하세요.

### 로깅 레벨 조정
개발/프로덕션 환경에 따라 로깅 레벨을 다르게 설정하세요:
```properties
# 개발
logging.level.org.example.livehub=DEBUG

# 프로덕션
logging.level.org.example.livehub=WARN
```

## 4. application.properties 분리

환경별로 설정 파일을 분리하는 것을 권장합니다:
- `application.properties` (공통 설정)
- `application-dev.properties` (개발 환경)
- `application-prod.properties` (프로덕션 환경)

실행 시 프로필 지정:
```bash
java -jar app.jar --spring.profiles.active=prod
```
