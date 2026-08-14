package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    Optional<Etudiant> findByEmail(String email);

    boolean existsByMatricule(String matricule);

    /** Retrouver l'étudiant lié à un compte utilisateur */
    Optional<Etudiant> findByUtilisateurUsername(String username);

    List<Etudiant> findByClasseIdOrderByNomAsc(Long classeId);
}