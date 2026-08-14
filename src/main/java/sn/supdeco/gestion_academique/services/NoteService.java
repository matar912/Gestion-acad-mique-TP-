package sn.supdeco.gestion_academique.services;

import sn.supdeco.gestion_academique.entities.Note;
import sn.supdeco.gestion_academique.repositories.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> findAll() {
        return noteRepository.findAll();
    }

    public Note findById(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note introuvable avec l'id : " + id));
    }

    public List<Note> findByInscriptionId(Long inscriptionId) {
        return noteRepository.findByInscriptionId(inscriptionId);
    }

    public Note save(Note note) {
        return noteRepository.save(note);
    }

    public void deleteById(Long id) {
        noteRepository.deleteById(id);
    }

    // Calcule la moyenne pondérée des notes d'une inscription
    public double calculerMoyenne(Long inscriptionId) {
        List<Note> notes = noteRepository.findByInscriptionId(inscriptionId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        double sommeValeursPonderees = 0.0;
        double sommeCoefficients = 0.0;
        for (Note note : notes) {
            sommeValeursPonderees += note.getValeur() * note.getCoefficient();
            sommeCoefficients += note.getCoefficient();
        }
        return sommeCoefficients == 0 ? 0.0 : sommeValeursPonderees / sommeCoefficients;
    }
}