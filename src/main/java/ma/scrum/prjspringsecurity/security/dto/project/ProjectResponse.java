package ma.scrum.prjspringsecurity.security.dto.project;


public record ProjectResponse(
        Long id,
        String name,
        String description
) {}
