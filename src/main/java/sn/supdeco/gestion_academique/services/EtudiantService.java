package sn.supdeco.gestion_academique.services;

import sn.supdeco.gestion_academique.entities.Etudiant;
import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.EtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final UtilisateurService utilisateurService;

    public EtudiantService(EtudiantRepository etudiantRepository, UtilisateurService utilisateurService) {
        this.etudiantRepository = etudiantRepository;
        this.utilisateurService = utilisateurService;
    }

    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    public Etudiant findById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable avec l'id : " + id));
    }

    public Etudiant save(Etudiant etudiant) {
        if (etudiant.getId() == null && etudiantRepository.existsByMatricule(etudiant.getMatricule())) {
            throw new RuntimeException("Un étudiant avec ce matricule existe déjà");
        }

        // Si aucun compte utilisateur n'est lié, en créer un automatiquement avec Password1
        if (etudiant.getUtilisateur() == null) {
            Utilisateur user = new Utilisateur();
            user.setUsername(etudiant.getMatricule());
            user.setPassword("Password1");
            user.setNom(etudiant.getNom());
            user.setPrenom(etudiant.getPrenom());
            user.setRole(Role.ETUDIANT);
            user = utilisateurService.save(user);
            etudiant.setUtilisateur(user);
        }

        return etudiantRepository.save(etudiant);
    }

    public void deleteById(Long id) {
        etudiantRepository.deleteById(id);
    }
}