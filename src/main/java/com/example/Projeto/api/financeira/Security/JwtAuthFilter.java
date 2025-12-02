package com.example.Projeto.api.financeira.Security;

import com.example.Projeto.api.financeira.Entity.User;
import com.example.Projeto.api.financeira.Repository.UserRepository;
import com.example.Projeto.api.financeira.Service.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    // Injeção via construtor: mais segura e testável
    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();

        // valida básico do token antes de tudo
        if (!jwtService.validateToken(token)) {
            // opcional: retornar 401 imediatamente
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String email = jwtService.getEmailFromToken(token);
        if (email == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // evita sobrescrever autenticação já existente
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            Optional<User> maybeUser = userRepository.findByEmail(email);

            if (maybeUser.isPresent()) {
                User user = maybeUser.get();

                // transforma role (enum) em GrantedAuthority esperado pelo Spring
                GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());
                List<GrantedAuthority> authorities = List.of(authority);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(user, null, authorities);

                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                // usuário não encontrado
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
