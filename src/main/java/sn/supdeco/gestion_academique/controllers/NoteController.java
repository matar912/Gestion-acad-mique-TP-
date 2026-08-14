package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.Inscription;
import sn.supdeco.gestion_academique.entities.Note;
import sn.supdeco.gestion_academique.entities.Role;
import sn.supdeco.gestion_academique.entities.Utilisateur;
import sn.supdeco.gestion_academique.security.CustomUserDetails;
import sn.supdeco.gestion_academique.services.InscriptionService;
import sn.supdeco.gestion_academique.services.NoteService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;
    private final InscriptionService inscriptionService;

    public NoteController(NoteService noteService, InscriptionService inscriptionService) {
        this.noteService = noteService;
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("notes", noteService.findAll());
        return "notes/list";
    }

    @GetMapping("/inscription/{inscriptionId}")
    public String parInscription(@PathVariable Long inscriptionId, Model model) {
        model.addAttribute("inscription", inscriptionService.findById(inscriptionId));
        model.addAttribute("notes", noteService.findByInscriptionId(inscriptionId));
        model.addAttribute("moyenne", noteService.calculerMoyenne(inscriptionId));
        return "notes/par_inscription";
    }

    @GetMapping("/nouveau/{inscriptionId}")
    public String createForm(@PathVariable Long inscriptionId,
                             @AuthenticationPrincipal CustomUserDetails userDetails,
                             Model model) {
        Inscription inscription = inscriptionService.findById(inscriptionId);
        verifierDroitsEnseignant(inscription, userDetails.getUtilisateur());

        Note note = new Note();
        note.setInscription(inscription);
        model.addAttribute("note", note);
        return "notes/form";
    }

    @GetMapping("/{id}/modifier/{inscriptionId}")
    public String editForm(@PathVariable Long id,
                           @PathVariable Long inscriptionId,
                           @AuthenticationPrincipal CustomUserDetails userDetails,
                           Model model) {
        Inscription inscription = inscriptionService.findById(inscriptionId);
        verifierDroitsEnseignant(inscription, userDetails.getUtilisateur());

        Note note = noteService.findById(id);
        model.addAttribute("note", note);
        return "notes/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Note note,
                       @RequestParam Long inscriptionId,
                       @AuthenticationPrincipal CustomUserDetails userDetails,
                       RedirectAttributes redirectAttributes) {
        Inscription inscription = inscriptionService.findById(inscriptionId);
        verifierDroitsEnseignant(inscription, userDetails.getUtilisateur());

        note.setInscription(inscription);
        noteService.save(note);
        redirectAttributes.addFlashAttribute("success", "Note enregistrée avec succès.");
        return "redirect:/notes/inscription/" + inscriptionId;
    }

    @GetMapping("/{id}/supprimer/{inscriptionId}")
    public String delete(@PathVariable Long id,
                         @PathVariable Long inscriptionId,
                         @AuthenticationPrincipal CustomUserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        Inscription inscription = inscriptionService.findById(inscriptionId);
        verifierDroitsEnseignant(inscription, userDetails.getUtilisateur());

        noteService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Note supprimée.");
        return "redirect:/notes/inscription/" + inscriptionId;
    }

    private void verifierDroitsEnseignant(Inscription inscription, Utilisateur user) {
        if (user.getRole() != Role.ENSEIGNANT) {
            throw new AccessDeniedException("L'ajout et la modification des notes sont réservés aux enseignants.");
        }
        if (inscription.getCours().getEnseignant() == null ||
            !inscription.getCours().getEnseignant().getId().equals(user.getId())) {
            throw new AccessDeniedException("Accès refusé : Vous ne pouvez attribuer des notes qu'aux étudiants de vos propres cours.");
        }
    }
}
