package fr.umontpellier.iut.ptcg.cartes.dresseur;

import java.util.ArrayList;
import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

public class FanClubPokemon extends CarteSupporter {
    public FanClubPokemon() {
        super("Fan Club Pokémon", "UPR133");
    }

    @Override
    public void executerEffet(Joueur joueur) {
        List<Bouton> boutons = new ArrayList<>();

        // Récupérer tous les Pokémon de base de la pioche
        for (Carte c : joueur.getPioche()) {
            if (c.estPokemonDeBase()) {
                boutons.add(new Bouton(c.getNom(), c.getMessage()));
            }
        }

        if (boutons.isEmpty()) {
            joueur.log("Aucun Pokémon de base dans la pioche.");
            return;
        }

        List<Carte> selection = new ArrayList<>();

        for (int i = 0; i < 2 && !boutons.isEmpty(); i++) {
            String choix = joueur.choisir("Choisissez un Pokémon de base à ajouter à votre main (ou passez)", null, boutons, true);
            if (choix.isEmpty()) {
                break;
            }

            Carte c = Carte.get(Utils.getArgument(choix));
            if (c != null) {
                joueur.getMain().add(c);
                joueur.removePioche(c);
                selection.add(c);

                boutons.removeIf(b -> b.valeur().equals(choix));
            }
        }

        if (!selection.isEmpty()) {
            joueur.log(joueur.getNom() + " ajoute à sa main : " +
                String.join(", ", selection.stream().map(Carte::getNom).toList()));
            joueur.melangerPioche();
        }
    }
}
