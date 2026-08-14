package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Classe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClasseRepository extends JpaRepository<Classe, Long> {
    Optional<Classe> findByNom(String nom);
    List<Classe> findAllByOrderByNomAsc();
}
