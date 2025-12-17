package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class Cynthia extends CarteSupporter {
    public Cynthia() {
        super("Cynthia", "UPR119");
    }
     @Override
    public void executerEffet(Joueur joueur) {
        // Mélanger la main avec la pioche 
        joueur.getPioche().addAll(joueur.getMain());
        joueur.getMain().clear();

        // Mélanger le deck et la pioche 
        joueur.melangerPioche();

        // Piocher 6 cartes
         if(joueur.getPioche().size() >= 6) {
             joueur.piocherCarte(6);

         }
         else {
             joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
         }

        
        


    }
}
