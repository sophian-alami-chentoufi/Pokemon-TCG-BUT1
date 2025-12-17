package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class Lilie extends CarteSupporter {
    public Lilie() {
        super("Lilie", "UPR125");
    }
    @Override
    public void executerEffet(Joueur joueur) {
        int tailleMain = joueur.getMain().size();
        int maxCartes = joueur.estPremierTour() ? 8 : 6;
        
        if (tailleMain >= maxCartes) {
            joueur.log("Lilie n'a aucun effet car " + joueur.getNom() + " a déjà " + tailleMain + " cartes en main.");
            return;
        }
        
        int cartesAPiocher = maxCartes - tailleMain;
        if(joueur.getPioche().size() >= 8) {
            joueur.piocherCarte(cartesAPiocher);
        }
        else {
            joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
        }
        joueur.log(joueur.getNom() + " pioche " + cartesAPiocher + " carte(s) avec Lilie.");
        
        
    }
}
