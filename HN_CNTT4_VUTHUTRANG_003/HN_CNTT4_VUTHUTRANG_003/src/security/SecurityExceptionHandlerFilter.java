package security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter nay duoc dat o vi tri rat som trong security chain.
 * Muc dich: bat tap trung cac loi xac thuc phat sinh o cac filter phia sau,
 * sau do uy quyen cho AuthenticationEntryPoint ghi response JSON thong nhat.
 */
public class SecurityExceptionHandlerFilter extends OncePerRequestFilter {
    private final AuthenticationEntryPoint authenticationEntryPoint;

    public SecurityExceptionHandlerFilter(AuthenticationEntryPoint authenticationEntryPoint) {
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (JwtException exception) {
            authenticationEntryPoint.commence(
                    request,
                    response,
                    new JwtAuthenticationException("Token khong hop le hoac sai chu ky", exception)
            );
        } catch (AuthenticationException exception) {
            authenticationEntryPoint.commence(request, response, exception);
        }
    }
}
