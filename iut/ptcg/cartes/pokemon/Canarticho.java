package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;

/**
 * Remarque : Étant donné qu'il n'y a pas de cartes Outil dans les cartes
 * programmées dans ce projet, le texte descriptif de l'attaque "Destructeur
 * d'Outils" peut être totalement ignoré.
 */
public class Canarticho extends CartePokemonBase {
    public Canarticho() {
        super(
                "Canarticho",
                "TEU127",
                80,
                Type.INCOLORE,
                Type.ELECTRIQUE,
                Type.COMBAT,
                1);
        ajouterAttaque(new Attaque("Collecte",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {

                if(joueur.getPioche().size() >= 2) {
                    joueur.piocherCarte(2);
                    joueur.log(joueur.getNom()+": Canarticho a utilisé Collecte");
                }
                else {
                    joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
                }
            }
        });
        ajouterAttaque(new Attaque("Destructeur d'Outils",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Canarticho a utilisé Destructeur d'Outils");
                joueur.appliquerDegatsAttaque(20);
            }
        });
    }
}
