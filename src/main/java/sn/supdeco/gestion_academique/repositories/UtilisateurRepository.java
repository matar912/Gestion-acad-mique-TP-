package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.entities.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByUsername(String username);

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByUsername(String username);

    /** Tous les utilisateurs d'un rôle donné */
    List<Utilisateur> findByRole(Role role);

    /** Version paginée, pour les listes admin (étudiants / enseignants séparés) */
    Page<Utilisateur> findByRoleOrderByNomAsc(Role role, Pageable pageable);
}
