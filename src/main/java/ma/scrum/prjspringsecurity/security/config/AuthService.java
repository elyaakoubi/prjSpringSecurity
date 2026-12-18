
package ma.scrum.prjspringsecurity.security.config;

import lombok.RequiredArgsConstructor;
import ma.scrum.prjspringsecurity.entities.User;
import ma.scrum.prjspringsecurity.repositories.UserRepository;
import ma.scrum.prjspringsecurity.security.dto.auth.AuthResponse;
import ma.scrum.prjspringsecurity.security.dto.auth.LoginRequest;
import ma.scrum.prjspringsecurity.security.dto.reg.RegisterRequest;
import ma.scrum.prjspringsecurity.security.model.CustomUserDetails;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // Inscription
    @Transactional
    public void register(RegisterRequest request) {

        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException(
                    "Username déjà utilisé"
            );
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(
                passwordEncoder.encode(request.password())
        );
        user.setName(request.name());
        user.setEmail(request.email());

        userRepository.save(user);
    }

    // Authentification
    public AuthResponse login(LoginRequest request) {

        // 1. Authentifier l'utilisateur
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.username(),
                                request.password()
                        )
                );

        // 2. Récupérer l'utilisateur authentifié
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        // 3. Générer le JWT
        String token = jwtService.generateToken(userDetails);

        // 4. Construire la réponse
        return new AuthResponse(token, "Bearer");
    }
}
