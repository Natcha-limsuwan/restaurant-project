package ku.restaurant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 60_000;

    private record Attempt(int count, long start) {}

    private final Map<String, Attempt> attempts =
            new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equals(request.getMethod())
                && "/api/auth/login".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String ip = request.getRemoteAddr();
        long now = System.currentTimeMillis();

        attempts.entrySet().removeIf(
                e -> now - e.getValue().start() >= WINDOW_MS
        );

        Attempt attempt = attempts.compute(ip, (key, old) -> {
            if (old == null || now - old.start() >= WINDOW_MS) {
                return new Attempt(1, now);
            }
            return new Attempt(old.count() + 1, old.start());
        });

        if (attempt.count() > MAX_ATTEMPTS) {
            long retryAfter = Math.max(
                    1, (WINDOW_MS - (now - attempt.start()) + 999) / 1000
            );

            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setHeader("Cache-Control", "no-store");
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Too many login attempts. Please try again later.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}