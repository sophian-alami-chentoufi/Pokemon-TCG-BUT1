package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;

public abstract class CarteDresseur extends Carte {
    public CarteDresseur(String nom, String code) {
        super(nom, code);
    }
    
    // Cette méthode sera utilisée dans les sous-classes comme CarteSupporter ou CarteObjet
    public abstract void executerEffet(Joueur joueur);
    
    @Override
    public void jouer(Joueur joueur) {
        // Retirer de la main
        joueur.getMain().remove(this);         
        // Exécuter l'effet spécifique
        executerEffet(joueur);                 

        // Défausser la carte
        joueur.getDefausse().add(this);  
        joueur.log(getNom() + " a été jouée et défaussée."); // Log (optionnel)
    }
}
