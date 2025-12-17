package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public abstract class CarteSupporter extends CarteDresseur {
    public CarteSupporter(String nom, String code) {
        super(nom, code);
    }
    
    @Override
    public boolean peutJouer(Joueur joueur) {
        return !joueur.aJoueSupporterCeTour();
    }
    
    @Override
    public void jouer(Joueur joueur) {
        // Vérifie si un supporter a déjà été joué ce tour
        if (joueur.aJoueSupporterCeTour()) {
            joueur.log("Vous avez déjà joué un supporter ce tour.");
            return;
        }
        
        joueur.setJoueSupporterCeTour(true); // On marque qu’un supporter a été joué
        joueur.getMain().remove(this);       // Retirer de la main
        executerEffet(joueur);               // Exécuter l’effet du supporter   
        joueur.getDefausse().add(this);     // Défausser la carte
        joueur.log(getNom() + " a été joué comme supporter."); // Log optionnel
    }
    
    @Override
    public int getRangComparaison() {
        return 3;
    }
}
