package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    Optional<Cours> findByCode(String code);

    boolean existsByCode(String code);

    /** Cours enseignés par un enseignant donné */
    List<Cours> findByEnseignantUsername(String username);

    List<Cours> findByClasseId(Long classeId);
}