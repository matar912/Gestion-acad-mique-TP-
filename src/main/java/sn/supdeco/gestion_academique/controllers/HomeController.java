package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.ClasseRepository;
import sn.supdeco.gestion_academique.repositories.EtudiantRepository;
import sn.supdeco.gestion_academique.repositories.UtilisateurRepository;
import sn.supdeco.gestion_academique.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UtilisateurRepository utilisateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final ClasseRepository classeRepository;

    public HomeController(UtilisateurRepository utilisateurRepository,
                          EtudiantRepository etudiantRepository,
                          ClasseRepository classeRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.etudiantRepository = etudiantRepository;
        this.classeRepository = classeRepository;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Utilisateur user = userDetails.getUtilisateur();

        // Rediriger selon le rôle
        if (user.getRole() == Role.ETUDIANT) {
            return "redirect:/dashboard/etudiant";
        }
        if (user.getRole() == Role.ENSEIGNANT) {
            return "redirect:/dashboard/enseignant";
        }

        // ADMIN : afficher stats + classes (avec leurs étudiants) + enseignants
        long nbEtudiants = etudiantRepository.count();
        long nbEnseignants = utilisateurRepository.findByRole(Role.ENSEIGNANT).size();
        long nbAdmins = utilisateurRepository.findByRole(Role.ADMIN).size();

        model.addAttribute("username", user.getNom() + " " + user.getPrenom());
        model.addAttribute("nbEtudiants", nbEtudiants);
        model.addAttribute("nbEnseignants", nbEnseignants);
        model.addAttribute("nbAdmins", nbAdmins);
        model.addAttribute("enseignants", utilisateurRepository.findByRole(Role.ENSEIGNANT));
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "home";
    }
}
