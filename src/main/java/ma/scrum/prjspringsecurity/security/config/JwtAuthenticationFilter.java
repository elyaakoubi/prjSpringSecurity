package ma.scrum.prjspringsecurity.security.config;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import ma.scrum.prjspringsecurity.security.model.CustomUserDetails;
import ma.scrum.prjspringsecurity.security.service.CustomUserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Récupérer l'en-tête Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. Vérifier la présence du Bearer Token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // 3. Extraire l'identifiant depuis le JWT
            Long userId = jwtService.extractUserId(token);

            // 4. Vérifier qu'aucune authentification n'existe déjà
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Charger l'utilisateur depuis la base
                CustomUserDetails userDetails =
                        userDetailsService.loadUserById(userId);

                // 6. Construire l'objet Authentication
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // 7. Ajouter les détails de la requête
                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                // 8. Placer l'authentification dans le contexte
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (JwtException | IllegalArgumentException exception) {
            // Token invalide ou expiré : aucune authentification n'est créée.
            SecurityContextHolder.clearContext();

        } catch (UsernameNotFoundException exception) {
            // L'utilisateur associé au token n'existe plus.
            SecurityContextHolder.clearContext();
        }

        // 9. Continuer la chaîne des filtres
        filterChain.doFilter(request, response);
    }
}
