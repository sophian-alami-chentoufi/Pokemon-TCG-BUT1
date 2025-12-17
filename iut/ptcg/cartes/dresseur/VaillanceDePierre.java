package fr.umontpellier.iut.ptcg.cartes.dresseur;

import java.util.ArrayList;
import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.gui.Bouton;

public class VaillanceDePierre extends CarteSupporter {
    public VaillanceDePierre() {
        super("Vaillance de Pierre", "TEU135");
    }

    @Override
    public void executerEffet(Joueur joueur) {
        List<Bouton> boutons = new ArrayList<>();
        for (Carte carte : joueur.getDefausse()) {
            if (carte != null && (carte.estPokemonDeBase() || carte.estPokemonEvolutif() || carte.estEnergie())) {
                if (carte.getNom() != null && carte.getMessage() != null) {
                    boutons.add(new Bouton(carte.getNom(), carte.getMessage()));
                }
            }
        }

        if (boutons.isEmpty()) {
            joueur.log("Il n'y a aucune carte Pokémon ou Énergie de base dans votre défausse.");
            return;
        }

        int nbCartesChoisies = 0;
        while (nbCartesChoisies < 6 && !boutons.isEmpty()) {
            String choix = joueur.choisir("Choisissez une carte à mélanger dans votre deck (" + (nbCartesChoisies + 1) + "/6)", null, boutons, true);
            if (choix.isEmpty()) {
                break; // Le joueur a annulé
            }

            Carte carteChoisie = Carte.get(choix);
            if (carteChoisie != null) { // Ajouté pour éviter le crash
                joueur.removeDefausse(carteChoisie);
                joueur.addPioche(carteChoisie);
            } else {
                joueur.log("Erreur : carte choisie introuvable !");
            }

            boutons.removeIf(b -> b != null && choix.equals(b.valeur()));
            nbCartesChoisies++;
        }

        joueur.melangerPioche();
        joueur.log(joueur.getNom() + " a mélangé " + nbCartesChoisies + " carte(s) dans son deck grâce à Vaillance de Pierre.");
    }
}
