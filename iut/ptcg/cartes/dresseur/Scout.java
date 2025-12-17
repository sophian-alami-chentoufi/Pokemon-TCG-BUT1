package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class Scout extends CarteSupporter {
    public Scout() {
        super("Scout", "UNM189");
    }
    @Override
    public void executerEffet(Joueur joueur) {
        // Pioche 2 cartes
        if(joueur.getPioche().size() >= 2) {
            joueur.piocherCarte(2);
            joueur.log(joueur.getNom() + " pioche 2 cartes grâce à Scout.");
        } else {
            joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");

        }

        // Lance la pièce 
        boolean face = joueur.lancerPiece();
        if (face) {
            if(joueur.getPioche().size() >= 2) {
                joueur.piocherCarte(2);
                joueur.log(joueur.getNom() + " a obtenu face et pioche 2 cartes supplémentaires !");
            }
        } else {
            joueur.log(joueur.getNom() + " a obtenu pile.");
        }
    }
}

