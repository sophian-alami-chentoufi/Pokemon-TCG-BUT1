package fr.umontpellier.iut.ptcg.cartes.dresseur;

import java.util.ArrayList;
import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.gui.Bouton;

public class LevyEtTatia extends CarteSupporter {
    public LevyEtTatia() {
        super("Lévy et Tatia", "CES148");
    }

    @Override
    public void executerEffet(Joueur joueur) {
        List<Bouton> options = new ArrayList<>();
        options.add(new Bouton("MELANGER", "MELANGER"));

        for (Pokemon p : joueur.getBanc()) {
            if (p != null) {
                options.add(new Bouton(p.getCartePokemon().getNom(), p.getCartePokemon().getNom()));
            }
        }

        String choix = joueur.choisir("Choisissez l'effet de Lévy et Tatia :", null, options, false);

        if (choix.equals("MELANGER")) {
            List<Carte> main = new ArrayList<>(joueur.getMain());
            joueur.getMain().clear();
            joueur.getPioche().addAll(main);
            joueur.melangerPioche();
            if(joueur.getPioche().size() >= 5) {
                joueur.piocherCarte(5);
                joueur.log(joueur.getNom() + " mélange sa main dans sa pioche et pioche 5 cartes.");
            }
            else {
                joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
            }

        } else {
            for (Pokemon p : joueur.getBanc()) {
                if (p != null && p.getCartePokemon().getNom().equals(choix)) {
                    joueur.echangerActifContre(p);
                    joueur.log(joueur.getNom() + " échange son Pokémon Actif avec " + p.getCartePokemon().getNom() + ".");
                    break;
                }
            }
        }
    }
}
