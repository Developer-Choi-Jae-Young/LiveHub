package org.example.livehub.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.entity.UserDetailsImpl;
import org.example.livehub.entity.Users;
import org.example.livehub.service.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    private final JwtService jwtToken;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String accessToken = null;
        String refreshToken = null;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("accessToken")) {
                    accessToken = cookie.getValue(); // 액세스 토큰
                } else if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue(); // 리프레시 토큰
                }
            }
        }

        if (accessToken == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 토큰 소멸 시간 검증
        if (jwtToken.isExpired(accessToken)) {
            if (refreshToken != null) {
                if (jwtToken.isExpired(refreshToken)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                String userId = jwtToken.getUserId(refreshToken);
                long id = jwtToken.getId(refreshToken);
                String name = jwtToken.getName(refreshToken);
                String role = jwtToken.getRole(refreshToken);
                String newAccessToken = jwtToken.createAccessToken(userId, id, name, role,60 * 60 * 1000L); // 새로운 액세스 토큰 생성

                Cookie accessTokenCookie = new Cookie("accessToken", newAccessToken);
                accessTokenCookie.setPath("/");
                accessTokenCookie.setHttpOnly(true);
                accessTokenCookie.setMaxAge(60 * 60); // 1시간 동안 유효
                response.addCookie(accessTokenCookie);

                UserDetailsImpl userDetailsImpl = new UserDetailsImpl(Users.builder().userId(jwtToken.getUserId(newAccessToken)).role(jwtToken.getRole(newAccessToken)).build());
                Authentication authToken = new UsernamePasswordAuthenticationToken(userDetailsImpl, null, userDetailsImpl.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authToken);
                filterChain.doFilter(request, response);
                return;
            }
            // 리프레시 토큰이 없으면 401 Unauthorized 반환
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        UserDetailsImpl userDetailsImpl = new UserDetailsImpl(Users.builder().userId(jwtToken.getUserId(accessToken)).role(jwtToken.getRole(accessToken)).build());
        Authentication authToken = new UsernamePasswordAuthenticationToken(userDetailsImpl, null, userDetailsImpl.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authToken);

        filterChain.doFilter(request, response);
    }
}
