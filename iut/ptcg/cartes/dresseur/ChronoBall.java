package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class ChronoBall extends CarteObjet {
    public ChronoBall() {
        super("Chrono Ball", "SUM134");
    }
     @Override
    public void executerEffet(Joueur joueur) {
        for(int i = 0; i<2; i++) {
            if(joueur.lancerPiece()){
                List<Bouton> boutons = new ArrayList<>();
                for(Carte c : joueur.getPioche()){
                    if(c.estPokemonEvolutif()){
                        boutons.add(new Bouton(c.getNom(),c.getMessage()));
                    }
                }
                if(!boutons.isEmpty()) {
                    String choix = joueur.choisir("Choisissez un pokemon a ajouter a votre main", null, boutons, false);
                    Carte c = Carte.get(Utils.getArgument(choix));
                    joueur.addMain(c);
                    joueur.removePioche(c);
                    joueur.log("Vous avez choisis "+c.getNom());
                }
            }
        }
    }
}
