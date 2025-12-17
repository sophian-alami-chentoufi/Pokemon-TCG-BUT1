package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;

public class Roucool extends CartePokemonBase {
    public Roucool() {
        super(
                "Roucool",
                "TEU121",
                50,
                Type.INCOLORE,
                Type.ELECTRIQUE,
                Type.COMBAT,
                1);

        ajouterAttaque(new Attaque("Collecte",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                if(!joueur.getPioche().isEmpty()) {
                    joueur.piocherCarte(1);
                    joueur.log(joueur.getNom() + ": Roucool a utilisé Collecte");
                }
                else {
                    joueur.log("Vous ne pouvez pas piochez car vous n'avez plus de carte dans votre Deck !");
                }
            }
        });

        ajouterAttaque(new Attaque("Tornade",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Roucool a utilisé Tornade");
                joueur.appliquerDegatsAttaque(20);
            }
        });
    }
}
