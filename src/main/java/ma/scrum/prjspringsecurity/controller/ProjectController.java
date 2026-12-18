package ma.scrum.prjspringsecurity.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.scrum.prjspringsecurity.security.dto.project.AddProjectMemberRequest;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectMemberResponse;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectRequest;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectResponse;
import ma.scrum.prjspringsecurity.security.model.CustomUserDetails;
import ma.scrum.prjspringsecurity.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;



    // Créer un projet
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        ProjectResponse response =
                projectService.createProject(
                        request,
                        currentUser.getId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Ajouter un membre au projet
    @PostMapping("/{projectId}/members")
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        ProjectMemberResponse response =
                projectService.addMember(
                        projectId,
                        request,
                        currentUser.getId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PreAuthorize(
            "@projectAuthorizationService.hasRole" +
                    "(authentication.principal.id, #projectId, " +
                    "T(ma.scrum.prjspringsecurity.entities.ProjectRole).SCRUM_MASTER)"
    )

            @DeleteMapping("/{projectId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberUserId) {

        projectService.removeMember(projectId, memberUserId);

        return ResponseEntity.noContent().build();
    }
}