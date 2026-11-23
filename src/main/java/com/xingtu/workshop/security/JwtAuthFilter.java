package com.xingtu.workshop.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.mapper.WorkerMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final WorkerMapper workerMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                DecodedJWT jwt = jwtUtil.verify(token);
                Integer workerId = jwt.getClaim("workerId").asInt();
                Worker worker = workerMapper.selectById(workerId);
                if (worker != null && worker.getStatus() != null && worker.getStatus() == 1) {
                    LoginUser loginUser = new LoginUser(
                            worker.getId(),
                            worker.getWorkNo(),
                            worker.getName(),
                            worker.getPassword(),
                            worker.getIsAdmin() != null && worker.getIsAdmin() == 1,
                            true
                    );
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
