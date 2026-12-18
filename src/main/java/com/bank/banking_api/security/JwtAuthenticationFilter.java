
package com.bank.banking_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bank.banking_api.dao.TokenDAO;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final TokenDAO tokenDAO;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, TokenDAO tokenDAO) {
        this.jwtUtil = jwtUtil;
        this.tokenDAO = tokenDAO;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Read Authorization header
        String authHeader = request.getHeader("Authorization");

        // 2. Check whether Bearer token exists
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract JWT
        String token = authHeader.substring(7);

        // 4. Validate token
        if (jwtUtil.validateToken(token)
                && tokenDAO.isTokenActive(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 5. Extract username and role
            String username = jwtUtil.extractUsername(token);

            String role = jwtUtil.extractRole(token);

            // 6. Create authority
            List<SimpleGrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_" + role));

            // 7. Create authentication object
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authorities
                    );

            System.out.println("JWT username: " + username);
            System.out.println("JWT role: " + role);
            System.out.println("Granted authorities: " + authorities);

            // 8. Attach request details
            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            // 9. Store authentication in SecurityContext
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);
        }

        // 10. Continue filter chain
        filterChain.doFilter(request, response);
    }
}
