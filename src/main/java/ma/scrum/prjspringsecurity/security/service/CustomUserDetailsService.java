package ma.scrum.prjspringsecurity.security.service;



import lombok.RequiredArgsConstructor;
import ma.scrum.prjspringsecurity.security.model.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import ma.scrum.prjspringsecurity.repositories.UserRepository;
import ma.scrum.prjspringsecurity.entities.User;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Utilisateur introuvable : " + username
                        )
                );

        return new CustomUserDetails(user);
    }

    // Méthode personnalisée pour notre JWT
    public CustomUserDetails loadUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Utilisateur introuvable : " + id
                        )
                );

        return new CustomUserDetails(user);
    }
}

