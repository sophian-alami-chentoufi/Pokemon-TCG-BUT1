package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;

public class ProfEuphorbe extends CarteSupporter {
    public ProfEuphorbe() {
        super("Prof. Euphorbe", "SUM128");
    }
     @Override
    public void executerEffet(Joueur joueur) {
        if(joueur.getPioche().size() >=2) {
            joueur.piocherCarte(2);

        }
        else {
            joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
        }

        joueur.getAdversaire().getPokemonActif().setDegatsSubitAugmente(true);
        joueur.log("Vos dégats seront augmenté de 20 durant ce tour !");
        //Ici je dit: le pokemon actif de mon adverse aura les dégats subit qui vont etre augmenté
    }
}
