package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class Tili extends CarteSupporter {
    public Tili() {
        super("Tili", "CES132");
    }
    @Override
    public void executerEffet(Joueur joueur) {
        // Le joueur pioche 3 cartes
        if(joueur.getPioche().size() >= 3 ){
            joueur.piocherCarte(3);
            joueur.log(joueur.getNom() + " pioche 3 cartes grâce à Tili.");
        }
        else{
            joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
        }
    }
}