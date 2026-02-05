package org.example.livehub.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.entity.UserDetailsImpl;
import org.example.livehub.entity.Users;
import org.example.livehub.service.JwtService;
import org.example.livehub.util.CookieUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String accessToken = null;
        String refreshToken = null;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("accessToken".equals(cookie.getName())) {
                    accessToken = cookie.getValue();
                } else if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                }
            }
        }

        if (accessToken == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 액세스 토큰이 만료된 경우 리프레시 토큰으로 갱신 시도
        if (jwtService.isExpired(accessToken)) {
            if (!handleTokenRefresh(refreshToken, response)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            // 새로운 액세스 토큰이 쿠키에 추가되었으므로 재귀적으로 처리하지 않고 다음으로 진행
        }

        // 유효한 액세스 토큰으로 인증 설정
        setAuthentication(accessToken);
        filterChain.doFilter(request, response);
    }

    /**
     * 리프레시 토큰을 사용하여 액세스 토큰 갱신
     *
     * @return 갱신 성공 여부
     */
    private boolean handleTokenRefresh(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || jwtService.isExpired(refreshToken)) {
            return false;
        }

        String userId = jwtService.getUserId(refreshToken);
        long id = jwtService.getId(refreshToken);
        String name = jwtService.getName(refreshToken);
        String role = jwtService.getRole(refreshToken);

        String newAccessToken = jwtService.createAccessToken(userId, id, name, role);
        CookieUtil.addSecureCookie(response, "accessToken", newAccessToken, AppConstants.TimeConstants.ONE_HOUR_SECONDS);

        setAuthentication(newAccessToken);
        return true;
    }

    /**
     * SecurityContext에 인증 정보 설정
     */
    private void setAuthentication(String token) {
        UserDetailsImpl userDetailsImpl = new UserDetailsImpl(
                Users.builder()
                        .userId(jwtService.getUserId(token))
                        .role(jwtService.getRole(token))
                        .build()
        );
        Authentication authToken = new UsernamePasswordAuthenticationToken(
                userDetailsImpl, null, userDetailsImpl.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}
