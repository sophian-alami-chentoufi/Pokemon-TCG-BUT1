package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class Copieuse extends CarteSupporter {
    public Copieuse() {
        super("Copieuse", "CES127");
    }
    @Override
    public void executerEffet(Joueur joueur) {
        // Mélanger la main avec la pioche
        joueur.getPioche().addAll(joueur.getMain());
        joueur.getMain().clear();
        joueur.melangerPioche();
        
        // Récupérer le nombre de cartes dans la main de l'adversaire
        int nbCartesAdversaire = joueur.getAdversaire().getMain().size();
        
        // Piocher autant de cartes
        joueur.piocherCarte(nbCartesAdversaire);
        
    }
}
