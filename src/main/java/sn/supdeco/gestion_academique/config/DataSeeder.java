package sn.supdeco.gestion_academique.config;

import sn.supdeco.gestion_academique.entities.*;
import sn.supdeco.gestion_academique.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final CoursRepository coursRepository;
    private final InscriptionRepository inscriptionRepository;
    private final NoteRepository noteRepository;
    private final ClasseRepository classeRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42); // seed fixe = résultats reproductibles

    private static final String[] NOMS_CLASSES = {
        "L1 GESTION", "L2 MARKETING", "L3 FINANCE", "L1 INFORMATIQUE"
    };

    private static final String[] NOMS_FAMILLE = {
        "Diop", "Fall", "Ndiaye", "Sarr", "Ba", "Sow", "Gueye", "Diallo", "Faye", "Mbaye",
        "Sy", "Cisse", "Thiam", "Kane", "Diagne", "Ndoye", "Sene", "Toure", "Camara", "Sagna",
        "Diatta", "Diouf", "Wade", "Seck", "Gning", "Coly", "Badji", "Tine", "Niang", "Sy"
    };

    private static final String[] PRENOMS_H = {
        "Moussa", "Ibrahima", "Ousmane", "Cheikh", "Modou", "Abdoulaye", "Serigne", "Mamadou",
        "Alioune", "Pape", "Souleymane", "Malick", "Babacar", "Assane", "Lamine"
    };

    private static final String[] PRENOMS_F = {
        "Awa", "Fatou", "Aminata", "Mariama", "Khady", "Ndeye", "Rokhaya", "Fatoumata",
        "Aissatou", "Coumba", "Astou", "Adama", "Bineta", "Sokhna", "Marieme"
    };

    // Pool de cours par domaine, réutilisé et réparti entre les 4 classes (3 à 7 cours par classe)
    private static final String[][] POOL_COURS = {
        {"GES101", "Introduction au Management", "4"},
        {"GES102", "Comptabilité Générale", "5"},
        {"GES103", "Droit des Affaires", "3"},
        {"GES104", "Économie Générale", "4"},
        {"GES105", "Communication d'Entreprise", "3"},
        {"MKT101", "Marketing Fondamental", "4"},
        {"MKT102", "Étude de Marché", "3"},
        {"MKT103", "Marketing Digital", "4"},
        {"MKT104", "Comportement du Consommateur", "3"},
        {"FIN101", "Finance d'Entreprise", "5"},
        {"FIN102", "Analyse Financière", "4"},
        {"FIN103", "Fiscalité", "3"},
        {"FIN104", "Marchés Financiers", "4"},
        {"INF101", "Algorithmique & Programmation", "5"},
        {"INF102", "Bases de Données", "4"},
        {"INF103", "Développement Web", "5"},
        {"INF104", "Réseaux Informatiques", "3"},
        {"ENG101", "Anglais des Affaires", "3"},
        {"ENG102", "Anglais Professionnel Avancé", "2"},
        {"STA101", "Statistiques Appliquées", "3"}
    };

    public DataSeeder(UtilisateurRepository utilisateurRepository, EtudiantRepository etudiantRepository,
                       CoursRepository coursRepository, InscriptionRepository inscriptionRepository,
                       NoteRepository noteRepository, ClasseRepository classeRepository,
                       PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.etudiantRepository = etudiantRepository;
        this.coursRepository = coursRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.noteRepository = noteRepository;
        this.classeRepository = classeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Rechargement complet : on repart de zéro si des données existent déjà
        if (!inscriptionRepository.findAll().isEmpty() || !etudiantRepository.findAll().isEmpty()) {
            System.out.println(">>> Nettoyage des anciennes données...");
            noteRepository.deleteAll();
            inscriptionRepository.deleteAll();
            coursRepository.deleteAll();
            etudiantRepository.deleteAll();
            utilisateurRepository.findByRole(Role.ETUDIANT).forEach(utilisateurRepository::delete);
            utilisateurRepository.findByRole(Role.ENSEIGNANT).forEach(utilisateurRepository::delete);
            classeRepository.deleteAll();
        }

        seedAdmin();
        List<Classe> classes = seedClasses();
        List<Utilisateur> enseignants = seedEnseignants();
        int totalEtudiants = seedEtudiantsEtInscriptions(classes, enseignants);

        System.out.println(">>> Base de données rechargée : " + classes.size() + " classes, "
            + totalEtudiants + " étudiants, " + enseignants.size() + " enseignants, "
            + coursRepository.count() + " cours, " + inscriptionRepository.count() + " inscriptions, "
            + noteRepository.count() + " notes.");
    }

    private void seedAdmin() {
        if (utilisateurRepository.findByUsername("admin").isEmpty()) {
            Utilisateur admin = new Utilisateur();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Password0"));
            admin.setNom("Administrateur");
            admin.setPrenom("Performics");
            admin.setEmail("admin@performics.sn");
            admin.setRole(Role.ADMIN);
            utilisateurRepository.save(admin);
            System.out.println(">>> ADMIN créé : admin / Password0");
        }
    }

    private List<Classe> seedClasses() {
        List<Classe> classes = new ArrayList<>();
        for (String nom : NOMS_CLASSES) {
            Classe c = new Classe();
            c.setNom(nom);
            classes.add(classeRepository.save(c));
        }
        System.out.println(">>> " + classes.size() + " classes créées");
        return classes;
    }

    /** Un enseignant par cours distinct nécessaire ; on prévoit large (12 enseignants) pour couvrir jusqu'à 4x7 cours. */
    private List<Utilisateur> seedEnseignants() {
        List<Utilisateur> enseignants = new ArrayList<>();
        int nbEnseignants = 12;
        for (int i = 0; i < nbEnseignants; i++) {
            int numero = i + 1;
            String matricule = String.format("ENS%03d", numero);
            boolean homme = random.nextBoolean();
            String nom = NOMS_FAMILLE[random.nextInt(NOMS_FAMILLE.length)];
            String prenom = homme ? PRENOMS_H[random.nextInt(PRENOMS_H.length)] : PRENOMS_F[random.nextInt(PRENOMS_F.length)];

            Utilisateur user = new Utilisateur();
            user.setUsername(matricule);
            user.setPassword(passwordEncoder.encode("Password2"));
            user.setNom(nom);
            user.setPrenom(prenom);
            user.setEmail("ens" + numero + "@performics.sn");
            user.setRole(Role.ENSEIGNANT);
            enseignants.add(utilisateurRepository.save(user));
        }
        System.out.println(">>> " + enseignants.size() + " comptes ENSEIGNANT créés — mot de passe : Password2");
        return enseignants;
    }

    /**
     * Pour chaque classe : 25 à 30 étudiants, et 3 à 7 cours assignés à la classe.
     * Chaque étudiant de la classe est automatiquement inscrit à tous les cours de sa classe,
     * avec 3 notes générées par inscription.
     */
    private int seedEtudiantsEtInscriptions(List<Classe> classes, List<Utilisateur> enseignants) {
        String[] typesEval = {"Devoir 1", "Devoir 2", "Examen final"};
        double[] coefficients = {1.0, 1.0, 2.0};

        int compteurEtudiant = 0;
        int compteurCoursGlobal = 0;
        List<String> poolMelange = new ArrayList<>(Arrays.asList(
            "GES101,GES102,GES103,GES104,GES105,MKT101,MKT102,MKT103,MKT104,FIN101,FIN102,FIN103,FIN104,INF101,INF102,INF103,INF104,ENG101,ENG102,STA101".split(",")
        ));

        for (Classe classe : classes) {
            // ── Cours de la classe : entre 3 et 7 ──
            int nbCours = 3 + random.nextInt(5); // 3 à 7 inclus
            List<int[]> indicesUtilises = new ArrayList<>();
            List<Cours> coursDeLaClasse = new ArrayList<>();
            Set<Integer> dejaChoisis = new HashSet<>();
            for (int c = 0; c < nbCours; c++) {
                int idx;
                do {
                    idx = random.nextInt(POOL_COURS.length);
                } while (!dejaChoisis.add(idx));

                String[] data = POOL_COURS[idx];
                compteurCoursGlobal++;
                Cours cours = new Cours();
                // code unique par classe (suffixe classe pour éviter les doublons de code)
                cours.setCode(data[0] + "-" + classe.getNom().substring(0, 2) + compteurCoursGlobal);
                cours.setIntitule(data[1]);
                cours.setCredits(Integer.parseInt(data[2]));
                cours.setEnseignant(enseignants.get(random.nextInt(enseignants.size())));
                cours.setClasse(classe);
                coursDeLaClasse.add(coursRepository.save(cours));
            }

            // ── Étudiants de la classe : entre 25 et 30 ──
            int nbEtudiants = 25 + random.nextInt(6); // 25 à 30 inclus
            for (int e = 0; e < nbEtudiants; e++) {
                compteurEtudiant++;
                String matricule = String.format("ETU%03d", compteurEtudiant);
                boolean homme = random.nextBoolean();
                String nom = NOMS_FAMILLE[random.nextInt(NOMS_FAMILLE.length)];
                String prenom = homme ? PRENOMS_H[random.nextInt(PRENOMS_H.length)] : PRENOMS_F[random.nextInt(PRENOMS_F.length)];
                String email = "etu" + compteurEtudiant + "@performics.sn";

                Utilisateur user = new Utilisateur();
                user.setUsername(matricule);
                user.setPassword(passwordEncoder.encode("Password1"));
                user.setNom(nom);
                user.setPrenom(prenom);
                user.setEmail(email);
                user.setRole(Role.ETUDIANT);
                user = utilisateurRepository.save(user);

                Etudiant etudiant = new Etudiant();
                etudiant.setMatricule(matricule);
                etudiant.setNom(nom);
                etudiant.setPrenom(prenom);
                etudiant.setEmail(email);
                etudiant.setDateNaissance(LocalDate.of(2000 + random.nextInt(5), 1 + random.nextInt(12), 1 + random.nextInt(28)));
                etudiant.setUtilisateur(user);
                etudiant.setClasse(classe);
                etudiant = etudiantRepository.save(etudiant);

                // Inscription automatique à tous les cours de sa classe
                for (Cours cours : coursDeLaClasse) {
                    Inscription inscription = new Inscription();
                    inscription.setEtudiant(etudiant);
                    inscription.setCours(cours);
                    inscription.setDateInscription(LocalDate.of(2026, 9, 1));
                    inscription = inscriptionRepository.save(inscription);

                    for (int n = 0; n < typesEval.length; n++) {
                        double valeur = 8 + random.nextInt(13); // 8 à 20
                        Note note = new Note();
                        note.setInscription(inscription);
                        note.setTypeEvaluation(typesEval[n]);
                        note.setValeur(valeur);
                        note.setCoefficient(coefficients[n]);
                        noteRepository.save(note);
                    }
                }
            }
            System.out.println(">>> Classe " + classe.getNom() + " : " + nbEtudiants + " étudiants, " + nbCours + " cours");
        }
        return compteurEtudiant;
    }
}
