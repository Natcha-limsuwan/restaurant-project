package ku.restaurant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ApiRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS = 100;
    private static final long WINDOW_MS = 60_000;

    private record RequestCount(int count, long start) {}

    private final Map<String, RequestCount> requests =
            new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return "OPTIONS".equals(request.getMethod())
                || !(path.equals("/api/restaurants")
                || path.startsWith("/api/restaurants/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            filterChain.doFilter(request, response);
            return;
        }

        String username = authentication.getName();
        long now = System.currentTimeMillis();

        requests.entrySet().removeIf(
                e -> now - e.getValue().start() >= WINDOW_MS
        );

        RequestCount count = requests.compute(username, (key, old) -> {

            if (old == null || now - old.start() >= WINDOW_MS) {
                return new RequestCount(1, now);
            }

            return new RequestCount(old.count() + 1, old.start());
        });

        if (count.count() > MAX_REQUESTS) {

            long retryAfter = Math.max(
                    1,
                    (WINDOW_MS - (now - count.start()) + 999) / 1000
            );

            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setHeader("Cache-Control", "no-store");
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"message\":\"Too many API requests. Please try again later.\"}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}