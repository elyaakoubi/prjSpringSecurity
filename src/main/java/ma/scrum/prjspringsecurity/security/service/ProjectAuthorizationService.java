package ma.scrum.prjspringsecurity.security.service;

import lombok.RequiredArgsConstructor;
import ma.scrum.prjspringsecurity.entities.ProjectRole;
import ma.scrum.prjspringsecurity.repositories.ProjectMemberRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectAuthorizationService {

    private final ProjectMemberRepository projectMemberRepository;
    public boolean hasRole(
            Long userId,
            Long projectId,
            ProjectRole role) {
        return projectMemberRepository
                .existsByUser_IdAndProject_IdAndRole(
                        userId,
                        projectId,
                        role
                );
    }
    public void checkScrumMaster(
            Long userId,
            Long projectId) {
        boolean authorized = hasRole(
                userId,
                projectId,
                ProjectRole.SCRUM_MASTER
        );
        if (!authorized) {
            throw new AccessDeniedException(
                    "Seul le Scrum Master de ce projet peut effectuer cette opération."
            );
        }
    }




}