package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class FaibloBall extends CarteObjet {
    public FaibloBall() {
        super("Faiblo Ball", "SUM123");
    }
     @Override
    public void executerEffet(Joueur joueur) {
         List<Bouton> boutons = new ArrayList<>();
         for(Carte c : joueur.getPioche()){
             if(c.estPokemonDeBase()){
                 boutons.add(new Bouton(c.getNom(),c.getMessage()));
             }
         }
         if(!boutons.isEmpty()){
             String choix = joueur.choisir("Choisissez un pokemon de base", null, boutons, false);
             Carte c = Carte.get(Utils.getArgument(choix));
             joueur.setCarteEnJeu(c);
             c.jouer(joueur);
             joueur.setCarteEnJeu(null);
             joueur.removePioche(c);
             joueur.melangerPioche();
         }
         else{
             joueur.log("Vous n'avez plus de pokemon de base");
         }
    }
}
