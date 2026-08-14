package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Etudiant;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.ClasseRepository;
import sn.supdeco.gestion_academique.repositories.UtilisateurRepository;
import sn.supdeco.gestion_academique.services.EtudiantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final UtilisateurRepository utilisateurRepository;
    private final ClasseRepository classeRepository;

    public EtudiantController(EtudiantService etudiantService,
                               UtilisateurRepository utilisateurRepository,
                               ClasseRepository classeRepository) {
        this.etudiantService = etudiantService;
        this.utilisateurRepository = utilisateurRepository;
        this.classeRepository = classeRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        model.addAttribute("etudiantsSansClasse", etudiantService.findAll().stream()
            .filter(e -> e.getClasse() == null)
            .toList());
        return "etudiants/list";
    }

    @GetMapping("/nouveau")
    public String createForm(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("comptesEtudiants",
            utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole().name().equals("ETUDIANT"))
                .toList());
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "etudiants/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.findById(id));
        model.addAttribute("comptesEtudiants",
            utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole().name().equals("ETUDIANT"))
                .toList());
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "etudiants/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Etudiant etudiant,
                       @RequestParam(required = false) Long utilisateurId,
                       @RequestParam(required = false) Long classeId,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            if (utilisateurId != null) {
                Utilisateur u = utilisateurRepository.findById(utilisateurId).orElse(null);
                etudiant.setUtilisateur(u);
            }
            if (classeId != null) {
                etudiant.setClasse(classeRepository.findById(classeId).orElse(null));
            } else {
                etudiant.setClasse(null);
            }
            etudiantService.save(etudiant);
            redirectAttributes.addFlashAttribute("success", "Étudiant enregistré avec succès.");
            return "redirect:/etudiants";
        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
            return "etudiants/form";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        etudiantService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Étudiant supprimé.");
        return "redirect:/etudiants";
    }
}
