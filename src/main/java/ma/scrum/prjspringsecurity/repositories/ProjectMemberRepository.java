package ma.scrum.prjspringsecurity.repositories;

import ma.scrum.prjspringsecurity.entities.ProjectMember;
import ma.scrum.prjspringsecurity.entities.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    Optional<ProjectMember> findByUser_IdAndProject_Id(
            Long userId,
            Long projectId
    );

    boolean existsByUser_IdAndProject_Id(
            Long userId,
            Long projectId
    );

    boolean existsByUser_IdAndProject_IdAndRole(
            Long userId,
            Long projectId,
            ProjectRole role
    );
}
