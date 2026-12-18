package ma.scrum.prjspringsecurity.security.dto.project;


import ma.scrum.prjspringsecurity.entities.ProjectRole;

public record ProjectMemberResponse(
        Long userId,
        String username,
        ProjectRole role
) {}
