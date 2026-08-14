package sn.supdeco.gestion_academique.services;

import sn.supdeco.gestion_academique.entities.Inscription;
import sn.supdeco.gestion_academique.repositories.InscriptionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;

    public InscriptionService(InscriptionRepository inscriptionRepository) {
        this.inscriptionRepository = inscriptionRepository;
    }

    public List<Inscription> findAll() {
        return inscriptionRepository.findAll();
    }

    public Page<Inscription> findAllPaginated(Pageable pageable) {
        return inscriptionRepository.findAll(pageable);
    }

    public Inscription findById(Long id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription introuvable avec l'id : " + id));
    }

    public List<Inscription> findByEtudiantId(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId);
    }

    public Inscription save(Inscription inscription) {
        boolean dejaInscrit = inscriptionRepository.existsByEtudiantIdAndCoursId(
                inscription.getEtudiant().getId(),
                inscription.getCours().getId()
        );
        if (dejaInscrit && inscription.getId() == null) {
            throw new RuntimeException("Cet étudiant est déjà inscrit à ce cours");
        }
        return inscriptionRepository.save(inscription);
    }

    public void deleteById(Long id) {
        inscriptionRepository.deleteById(id);
    }
}