package ku.restaurant.security;
import jakarta.servlet.http.*; import org.springframework.web.servlet.HandlerExceptionResolver; import ku.restaurant.service.CustomUserDetailsService;
public class JwtCookieAuthFilter extends JwtAuthFilter {public JwtCookieAuthFilter(JwtUtil j,CustomUserDetailsService u,HandlerExceptionResolver r){super(j,u,r);} @Override protected String extract(HttpServletRequest r){if(r.getCookies()!=null)for(Cookie c:r.getCookies())if(SecurityConfig.AUTH_COOKIE_NAME.equals(c.getName()))return c.getValue();return super.extract(r);} }
