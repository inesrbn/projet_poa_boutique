package com.boutique.user_service.securite;

import com.boutique.user_service.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    // Le filtre ne s'occupe que des routes protégées
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/users/me");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. l'en-tête doit ressembler à : "Bearer ..."
        String entete = request.getHeader("Authorization");
        if (entete == null || !entete.startsWith("Bearer ")) {
            refuser(response, "Jeton manquant");
            return;
        }

        // 2. vérifier le jeton (signature + expiration)
        Long userId;
        try {
            userId = jwtService.lireUserId(entete.substring(7)); // on enlève "Bearer "
        } catch (JwtException | IllegalArgumentException e) {
            refuser(response, "Jeton invalide ou expiré");
            return;
        }

        // 3. jeton bon : on range l'id pour le contrôleur, et on laisse passer
        request.setAttribute("userId", userId);
        chain.doFilter(request, response);
    }

    private void refuser(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);     // 401
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"erreur\":\"" + message + "\"}");
    }
}