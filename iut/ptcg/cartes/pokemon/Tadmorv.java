package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;

public class Tadmorv extends CartePokemonBase {
    public Tadmorv() {
        super(
                "Tadmorv",
                "UNM127",
                80,
                Type.OBSCURITE,
                Type.COMBAT,
                Type.PSY,
                2);

        ajouterAttaque(new Attaque("Collecte",this,Type.INCOLORE,0) {
            @Override
            public void attaquer(Joueur joueur) {
                if(joueur.getPioche().size() >= 2) {
                    joueur.piocherCarte(2);
                    joueur.log(joueur.getNom()+": Tadmorv a utilisé Collecte");
                }
                else {
                    joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
                }
            }
        });

        ajouterAttaque(new Attaque("Bomb-Beurk",this,Type.INCOLORE,3) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Tadmorv a utilisé Bomb-Beurk");
                joueur.appliquerDegatsAttaque(30);
            }
        });
    }
}
