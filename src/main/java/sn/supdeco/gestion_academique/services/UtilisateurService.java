package sn.supdeco.gestion_academique.services;

import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> findAll() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur findById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'id : " + id));
    }

    public Utilisateur save(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByUsername(utilisateur.getUsername()) && utilisateur.getId() == null) {
            throw new RuntimeException("Ce nom d'utilisateur existe déjà");
        }
        // On encode le mot de passe en clair avant de sauvegarder (jamais de mot de passe brut en base !)
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        return utilisateurRepository.save(utilisateur);
    }

    public void deleteById(Long id) {
        utilisateurRepository.deleteById(id);
    }
}