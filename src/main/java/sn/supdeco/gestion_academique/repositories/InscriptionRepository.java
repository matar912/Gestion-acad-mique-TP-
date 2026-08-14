package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Inscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    List<Inscription> findByEtudiantId(Long etudiantId);

    List<Inscription> findByCoursId(Long coursId);

    Page<Inscription> findByCoursId(Long coursId, Pageable pageable);

    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
}