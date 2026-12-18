package ma.scrum.prjspringsecurity.repositories;

import ma.scrum.prjspringsecurity.entities.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository
        extends JpaRepository<Project, Long> {
}