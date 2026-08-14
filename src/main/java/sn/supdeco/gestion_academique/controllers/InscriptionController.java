package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Inscription;
import sn.supdeco.gestion_academique.services.EtudiantService;
import sn.supdeco.gestion_academique.services.CoursService;
import sn.supdeco.gestion_academique.services.InscriptionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/inscriptions")
public class InscriptionController {

    private static final int TAILLE_PAGE = 15;

    private final InscriptionService inscriptionService;
    private final EtudiantService etudiantService;
    private final CoursService coursService;

    public InscriptionController(InscriptionService inscriptionService, EtudiantService etudiantService, CoursService coursService) {
        this.inscriptionService = inscriptionService;
        this.etudiantService = etudiantService;
        this.coursService = coursService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, TAILLE_PAGE);
        model.addAttribute("page", inscriptionService.findAllPaginated(pageable));
        return "inscription/list";
    }

    @GetMapping("/nouveau")
    public String createForm(Model model) {
        Inscription inscription = new Inscription();
        inscription.setDateInscription(LocalDate.now());
        model.addAttribute("inscription", inscription);
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("coursList", coursService.findAll());
        return "inscription/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Inscription inscription,
                        @RequestParam Long etudiantId,
                        @RequestParam Long coursId,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        inscription.setEtudiant(etudiantService.findById(etudiantId));
        inscription.setCours(coursService.findById(coursId));
        try {
            inscriptionService.save(inscription);
            redirectAttributes.addFlashAttribute("success", "Inscription enregistrée avec succès.");
            return "redirect:/inscriptions";
        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("etudiants", etudiantService.findAll());
            model.addAttribute("coursList", coursService.findAll());
            return "inscription/form";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        inscriptionService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Inscription supprimée.");
        return "redirect:/inscriptions";
    }
}
