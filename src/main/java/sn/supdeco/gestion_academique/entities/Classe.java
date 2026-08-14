package sn.supdeco.gestion_academique.entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "classe")
public class Classe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom; // ex: "L1 GESTION", "L2 MARKETING"

    @OneToMany(mappedBy = "classe")
    private List<Etudiant> etudiants;

    @OneToMany(mappedBy = "classe")
    private List<Cours> cours;

    public Classe() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public List<Etudiant> getEtudiants() { return etudiants; }
    public void setEtudiants(List<Etudiant> etudiants) { this.etudiants = etudiants; }
    public List<Cours> getCours() { return cours; }
    public void setCours(List<Cours> cours) { this.cours = cours; }
}
