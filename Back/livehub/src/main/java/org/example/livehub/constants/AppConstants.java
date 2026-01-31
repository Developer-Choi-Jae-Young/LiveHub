package org.example.livehub.constants;

/**
 * 애플리케이션 전체에서 사용되는 상수 정의
 * 
 * 매직 스트링/넘버를 방지하고 유지보수성을 향상시킵니다.
 */
public final class AppConstants {
    
    private AppConstants() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Boolean 값을 문자열로 표현 (Y/N)
     * TODO: 추후 boolean 타입으로 마이그레이션 권장
     */
    public static final class YesNo {
        public static final String YES = "Y";
        public static final String NO = "N";
        
        private YesNo() {}
        
        public static boolean isYes(String value) {
            return YES.equals(value);
        }
        
        public static boolean isNo(String value) {
            return NO.equals(value);
        }
        
        public static String fromBoolean(boolean value) {
            return value ? YES : NO;
        }
        
        public static boolean toBoolean(String value) {
            return YES.equals(value);
        }
    }
    
    /**
     * 사용자 역할 상수
     */
    public static final class UserRole {
        public static final String USER = "USER";
        public static final String ADMIN = "ADMIN";
        public static final String STREAMER = "STREAMER";
        
        private UserRole() {}
    }
    
    /**
     * 스트림 상태 상수
     */
    public static final class StreamStatus {
        public static final String LIVE = "Y";
        public static final String OFFLINE = "N";
        
        private StreamStatus() {}
    }
    
    /**
     * 시간 관련 상수 (밀리초)
     */
    public static final class TimeConstants {
        public static final long ONE_HOUR_MS = 60 * 60 * 1000L;
        public static final long ONE_DAY_MS = 24 * ONE_HOUR_MS;
        public static final long SEVEN_DAYS_MS = 7 * ONE_DAY_MS;
        public static final long THIRTY_DAYS_MS = 30 * ONE_DAY_MS;
        
        // 초 단위
        public static final int ONE_HOUR_SECONDS = 60 * 60;
        public static final int ONE_DAY_SECONDS = 24 * ONE_HOUR_SECONDS;
        public static final int THIRTY_DAYS_SECONDS = 30 * ONE_DAY_SECONDS;
        
        private TimeConstants() {}
    }
    
    /**
     * 랜덤 키 생성 관련 상수
     */
    public static final class RandomKey {
        public static final int MAX_RETRY_COUNT = 5;
        public static final int KEY_LENGTH = 32;
        
        private RandomKey() {}
    }
    
    /**
     * 파일 업로드 관련 상수
     */
    public static final class FileUpload {
        public static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB
        public static final String UPLOAD_DIR = "uploads";
        public static final String PROFILE_DIR = "uploads/user";
        
        private FileUpload() {}
    }
}
