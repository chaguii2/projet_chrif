package org.example.projet_pfe.entity;

public enum NiveauExpertise {
    DEBUTANT("Débutant"),
    INTERMEDIAIRE("Intermédiaire"),
    EXPERT("Expert");

    private final String libelle;

    NiveauExpertise(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
