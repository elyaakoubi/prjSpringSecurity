package ma.scrum.prjspringsecurity.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import ma.scrum.prjspringsecurity.entities.Project;
import ma.scrum.prjspringsecurity.entities.ProjectMember;
import ma.scrum.prjspringsecurity.entities.ProjectRole;
import ma.scrum.prjspringsecurity.entities.User;
import ma.scrum.prjspringsecurity.repositories.ProjectMemberRepository;
import ma.scrum.prjspringsecurity.repositories.ProjectRepository;
import ma.scrum.prjspringsecurity.repositories.UserRepository;
import ma.scrum.prjspringsecurity.security.dto.project.AddProjectMemberRequest;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectMemberResponse;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectRequest;
import ma.scrum.prjspringsecurity.security.dto.project.ProjectResponse;
import ma.scrum.prjspringsecurity.security.model.CustomUserDetails;
import ma.scrum.prjspringsecurity.security.service.ProjectAuthorizationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectAuthorizationService authorizationService;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;


    @Transactional
    public ProjectResponse createProject(
            ProjectRequest request,
            Long creatorId) {

        // 1. Récupérer le créateur
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Utilisateur introuvable"));

        // 2. Créer le projet
        Project project = new Project();
        project.setName(request.name());
        project.setDescription(request.description());

        project = projectRepository.save(project);

        // 3. Ajouter le créateur comme Scrum Master
        ProjectMember membership = new ProjectMember();
        membership.setUser(creator);
        membership.setProject(project);
        membership.setRole(ProjectRole.SCRUM_MASTER);

        projectMemberRepository.save(membership);

        // 4. Retourner le DTO
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription()
        );
    }


    @Transactional
    public void removeMember(
            Long projectId,
            Long memberUserId) {

        // 1. Récupérer l'utilisateur connecté
//        Authentication authentication =
//                SecurityContextHolder.getContext().getAuthentication();
//
//        CustomUserDetails currentUser =
//                (CustomUserDetails) authentication.getPrincipal();
//
//        Long currentUserId = currentUser.getId();
//
//        // 2. Vérifier que l'utilisateur connecté
//        // est Scrum Master de ce projet
//        authorizationService.checkScrumMaster(
//                currentUserId,
//                projectId
//        );

        // 3. Rechercher le membre à supprimer
        ProjectMember member =
                projectMemberRepository
                        .findByUser_IdAndProject_Id(
                                memberUserId,
                                projectId
                        )
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Ce membre n'appartient pas à ce projet."
                        ));

        // 4. Supprimer son appartenance
        projectMemberRepository.delete(member);
    }


    @Transactional
    public ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request,
            Long currentUserId) {

        // 1. Vérifier que le projet existe
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Projet introuvable"));

        // 2. Vérifier que l'utilisateur connecté
        // est le Scrum Master de CE projet
        authorizationService.checkScrumMaster(
                currentUserId,
                projectId
        );

        // 3. Rechercher l'utilisateur à ajouter
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() ->
                        new EntityNotFoundException("Utilisateur introuvable"));

        // 4. Vérifier qu'il n'est pas déjà membre
        if (projectMemberRepository.existsByUser_IdAndProject_Id(
                user.getId(), projectId)) {

            throw new IllegalArgumentException(
                    "Cet utilisateur est déjà membre du projet."
            );
        }

        // 5. Éviter d'attribuer un deuxième Scrum Master
        if (request.role() == ProjectRole.SCRUM_MASTER) {
            throw new IllegalArgumentException(
                    "Le rôle Scrum Master est réservé au créateur du projet. "
                            + "Utilisez une opération dédiée pour transférer ce rôle."
            );
        }

        // 6. Créer l'association utilisateur-projet
        ProjectMember member = new ProjectMember();
        member.setUser(user);
        member.setProject(project);
        member.setRole(request.role());

        projectMemberRepository.save(member);

        // 7. Retourner la réponse
        return new ProjectMemberResponse(
                user.getId(),
                user.getUsername(),
                member.getRole()
        );
    }

}