package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.repositories.UtilisateurRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    private static final int TAILLE_PAGE = 10;

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/etudiants")
    public String listeEtudiants(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, TAILLE_PAGE);
        model.addAttribute("page", utilisateurRepository.findByRoleOrderByNomAsc(Role.ETUDIANT, pageable));
        return "utilisateurs/etudiants";
    }

    @GetMapping("/enseignants")
    public String listeEnseignants(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, TAILLE_PAGE);
        model.addAttribute("page", utilisateurRepository.findByRoleOrderByNomAsc(Role.ENSEIGNANT, pageable));
        return "utilisateurs/enseignants";
    }
}
