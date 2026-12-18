package ma.scrum.prjspringsecurity.security.config;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.scrum.prjspringsecurity.security.dto.auth.AuthResponse;
import ma.scrum.prjspringsecurity.security.dto.auth.LoginRequest;
import ma.scrum.prjspringsecurity.security.dto.reg.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        System.out.println("test controller....");
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request) {

        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
