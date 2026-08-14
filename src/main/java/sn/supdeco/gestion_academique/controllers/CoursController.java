package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Cours;
import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.repositories.ClasseRepository;
import sn.supdeco.gestion_academique.repositories.UtilisateurRepository;
import sn.supdeco.gestion_academique.services.CoursService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cours")
public class CoursController {

    private final CoursService coursService;
    private final UtilisateurRepository utilisateurRepository;
    private final ClasseRepository classeRepository;

    public CoursController(CoursService coursService, UtilisateurRepository utilisateurRepository,
                            ClasseRepository classeRepository) {
        this.coursService = coursService;
        this.utilisateurRepository = utilisateurRepository;
        this.classeRepository = classeRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("coursList", coursService.findAll());
        return "cours/list";
    }

    @GetMapping("/nouveau")
    public String createForm(Model model) {
        model.addAttribute("cours", new Cours());
        model.addAttribute("enseignants", utilisateurRepository.findByRole(Role.ENSEIGNANT));
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "cours/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("cours", coursService.findById(id));
        model.addAttribute("enseignants", utilisateurRepository.findByRole(Role.ENSEIGNANT));
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "cours/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Cours cours,
                       @RequestParam(required = false) Long enseignantId,
                       @RequestParam(required = false) Long classeId,
                       RedirectAttributes redirectAttributes) {
        if (enseignantId != null) {
            Utilisateur enseignant = utilisateurRepository.findById(enseignantId).orElse(null);
            cours.setEnseignant(enseignant);
        }
        if (classeId != null) {
            cours.setClasse(classeRepository.findById(classeId).orElse(null));
        } else {
            cours.setClasse(null);
        }
        coursService.save(cours);
        redirectAttributes.addFlashAttribute("success", "Cours enregistré avec succès.");
        return "redirect:/cours";
    }

    @GetMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        coursService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Cours supprimé.");
        return "redirect:/cours";
    }
}
