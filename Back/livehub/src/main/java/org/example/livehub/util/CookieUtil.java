package org.example.livehub.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.example.livehub.constants.AppConstants;

public class CookieUtil {

    private CookieUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * 보안 설정이 적용된 쿠키를 생성하고 응답에 추가합니다.
     * - HttpOnly: JavaScript에서 접근 불가
     * - Secure: HTTPS에서만 전송
     * - SameSite=Strict: CSRF 공격 방지
     *
     * @param response HTTP 응답 객체
     * @param name     쿠키 이름
     * @param value    쿠키 값
     * @param maxAge   유효 시간 (초)
     */
    public static void addSecureCookie(HttpServletResponse response, String name, String value, int maxAge) {
        // SameSite 속성은 Set-Cookie 헤더로만 설정 가능
        String cookieHeader = String.format(
                "%s=%s; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=%d",
                name, value, maxAge
        );
        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * 여러 개의 보안 쿠키를 한번에 추가합니다.
     *
     * @param response     HTTP 응답 객체
     * @param accessToken  액세스 토큰
     * @param refreshToken 리프레시 토큰
     */
    public static void addAuthCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        addSecureCookie(response, "accessToken", accessToken, AppConstants.TimeConstants.ONE_HOUR_SECONDS);
        addSecureCookie(response, "refreshToken", refreshToken, AppConstants.TimeConstants.THIRTY_DAYS_SECONDS);
    }
}
