package ma.scrum.prjspringsecurity.security.dto.auth;


public record AuthResponse(
        String accessToken,
        String tokenType
) {}
