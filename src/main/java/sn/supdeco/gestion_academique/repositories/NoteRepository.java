package sn.supdeco.gestion_academique.repositories;

import sn.supdeco.gestion_academique.entities.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByInscriptionId(Long inscriptionId);
}