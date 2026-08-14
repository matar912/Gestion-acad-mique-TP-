package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Classe;
import sn.supdeco.gestion_academique.repositories.ClasseRepository;
import sn.supdeco.gestion_academique.repositories.EtudiantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/classes")
public class ClasseController {

    private final ClasseRepository classeRepository;
    private final EtudiantRepository etudiantRepository;

    public ClasseController(ClasseRepository classeRepository, EtudiantRepository etudiantRepository) {
        this.classeRepository = classeRepository;
        this.etudiantRepository = etudiantRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("classes", classeRepository.findAllByOrderByNomAsc());
        return "classes/list";
    }

    @GetMapping("/nouveau")
    public String createForm(Model model) {
        model.addAttribute("classe", new Classe());
        return "classes/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Classe classe, RedirectAttributes redirectAttributes) {
        classeRepository.save(classe);
        redirectAttributes.addFlashAttribute("success", "Classe enregistrée avec succès.");
        return "redirect:/classes";
    }

    @GetMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        classeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Classe supprimée.");
        return "redirect:/classes";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Classe classe = classeRepository.findById(id).orElseThrow();
        model.addAttribute("classe", classe);
        model.addAttribute("etudiants", etudiantRepository.findByClasseIdOrderByNomAsc(id));
        return "classes/detail";
    }
}
