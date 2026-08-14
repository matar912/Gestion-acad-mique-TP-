package sn.supdeco.gestion_academique.controllers;

import sn.supdeco.gestion_academique.entities.*;

import sn.supdeco.gestion_academique.repositories.*;
import sn.supdeco.gestion_academique.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard")
@Transactional(readOnly = true)
public class DashboardController {

    private final EtudiantRepository etudiantRepository;
    private final InscriptionRepository inscriptionRepository;
    private final CoursRepository coursRepository;

    public DashboardController(EtudiantRepository etudiantRepository,
                               InscriptionRepository inscriptionRepository,
                               CoursRepository coursRepository) {
        this.etudiantRepository = etudiantRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.coursRepository = coursRepository;
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD ÉTUDIANT
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/etudiant")
    public String dashboardEtudiant(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Utilisateur user = userDetails.getUtilisateur();

        Optional<Etudiant> etudiantOpt = etudiantRepository.findByUtilisateurUsername(user.getUsername());

        if (etudiantOpt.isEmpty()) {
            model.addAttribute("message", "Votre profil étudiant n'est pas encore configuré. Contactez l'administrateur.");
            model.addAttribute("username", user.getNom() + " " + user.getPrenom());
            return "dashboard/etudiant";
        }

        Etudiant etudiant = etudiantOpt.get();

        List<Inscription> inscriptions = inscriptionRepository.findByEtudiantId(etudiant.getId());

        // Camarades : étudiants de la même classe (regroupement officiel)
        Set<Etudiant> camarades = new LinkedHashSet<>();
        if (etudiant.getClasse() != null) {
            List<Etudiant> memeClasse = etudiantRepository.findByClasseIdOrderByNomAsc(etudiant.getClasse().getId())
                .stream()
                .filter(e -> !e.getId().equals(etudiant.getId()))
                .collect(Collectors.toList());
            camarades.addAll(memeClasse);
        }
        // + camarades via cours communs (au cas où pas encore de classe assignée)
        for (Inscription insc : inscriptions) {
            List<Inscription> autresInsc = inscriptionRepository.findByCoursId(insc.getCours().getId());
            for (Inscription autre : autresInsc) {
                if (!autre.getEtudiant().getId().equals(etudiant.getId())) {
                    camarades.add(autre.getEtudiant());
                }
            }
        }

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("inscriptions", inscriptions);
        model.addAttribute("camarades", camarades);
        model.addAttribute("username", user.getNom() + " " + user.getPrenom());
        return "dashboard/etudiant";
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD ENSEIGNANT
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/enseignant")
    public String dashboardEnseignant(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Utilisateur user = userDetails.getUtilisateur();

        List<Cours> mesCours = coursRepository.findByEnseignantUsername(user.getUsername());

        // Regroupement par classe : une classe apparaît une fois, avec la liste
        // de SES cours enseignés par ce professeur (une classe peut avoir plusieurs
        // cours du même enseignant, on ne veut pas dupliquer la classe).
        Map<Classe, List<Cours>> coursParClasse = new LinkedHashMap<>();
        for (Cours c : mesCours) {
            if (c.getClasse() == null) continue;
            coursParClasse.computeIfAbsent(c.getClasse(), k -> new ArrayList<>()).add(c);
        }

        model.addAttribute("coursParClasse", coursParClasse);
        model.addAttribute("username", user.getNom() + " " + user.getPrenom());
        return "dashboard/enseignant";
    }

    @GetMapping("/enseignant/cours/{coursId}")
    public String etudiantsDuCours(@PathVariable Long coursId,
                                   @RequestParam(defaultValue = "0") int page,
                                   @AuthenticationPrincipal CustomUserDetails userDetails,
                                   Model model) {
        Utilisateur user = userDetails.getUtilisateur();
        Cours cours = coursRepository.findById(coursId)
            .orElseThrow(() -> new RuntimeException("Cours introuvable"));

        if (cours.getEnseignant() == null || !cours.getEnseignant().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                "Vous ne pouvez consulter que les étudiants de vos propres cours.");
        }

        org.springframework.data.domain.Pageable pageable =
            org.springframework.data.domain.PageRequest.of(page, 15);
        org.springframework.data.domain.Page<Inscription> inscriptions =
            inscriptionRepository.findByCoursId(coursId, pageable);

        model.addAttribute("cours", cours);
        model.addAttribute("page", inscriptions);
        return "dashboard/etudiants-cours";
    }
}
