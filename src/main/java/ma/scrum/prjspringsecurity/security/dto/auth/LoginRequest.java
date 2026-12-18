package ma.scrum.prjspringsecurity.security.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "Le username est obligatoire")
        String username,

        @NotBlank(message = "Le password est obligatoire")
        String password

) {}
