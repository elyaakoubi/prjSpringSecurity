package ma.scrum.prjspringsecurity.security.dto.project;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.scrum.prjspringsecurity.entities.ProjectRole;

public record AddProjectMemberRequest(
        @NotBlank(message = "Le username est obligatoire")
        String username,

        @NotNull(message = "Le rôle est obligatoire")
        ProjectRole role
) {}

