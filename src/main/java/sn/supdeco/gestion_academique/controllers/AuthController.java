package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Etudiant;
import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.EtudiantRepository;
import sn.supdeco.gestion_academique.services.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;
    private final EtudiantRepository etudiantRepository;

    public AuthController(UtilisateurService utilisateurService, EtudiantRepository etudiantRepository) {
        this.utilisateurService = utilisateurService;
        this.etudiantRepository = etudiantRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // cherche src/main/resources/templates/login.html
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        model.addAttribute("roles", Role.values());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute Utilisateur utilisateur, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (utilisateur.getPassword() == null || utilisateur.getPassword().isBlank()) {
                if (utilisateur.getRole() == Role.ENSEIGNANT) {
                    utilisateur.setPassword("Password2");
                } else if (utilisateur.getRole() == Role.ETUDIANT) {
                    utilisateur.setPassword("Password1");
                }
            }

            Utilisateur savedUser = utilisateurService.save(utilisateur);

            // Si c'est un étudiant, lui créer automatiquement son profil Etudiant lié
            if (savedUser.getRole() == Role.ETUDIANT) {
                if (!etudiantRepository.existsByMatricule(savedUser.getUsername())) {
                    Etudiant etudiant = new Etudiant();
                    etudiant.setMatricule(savedUser.getUsername());
                    etudiant.setNom(savedUser.getNom());
                    etudiant.setPrenom(savedUser.getPrenom());
                    etudiant.setEmail(savedUser.getEmail());
                    etudiant.setTelephone(savedUser.getTelephone());
                    etudiant.setUtilisateur(savedUser);
                    etudiantRepository.save(etudiant);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Compte " + savedUser.getRole() + " créé avec succès (" + savedUser.getUsername() + ").");
            return "redirect:/register";
        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("roles", Role.values());
            return "register";
        }
    }
}