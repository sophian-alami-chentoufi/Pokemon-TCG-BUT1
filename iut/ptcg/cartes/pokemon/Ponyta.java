package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;

public class Ponyta extends CartePokemonBase {
    public Ponyta() {
        super(
                "Ponyta",
                "TEU017",
                70,
                Type.FEU,
                Type.EAU,
                null,
                1);

        ajouterAttaque(new Attaque("Charbon mutant",this,Type.FEU,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Ponyta a utilisé Charbon mutant");
                joueur.appliquerDegatsAttaque(10);
            }
        });

        ajouterAttaque(new Attaque("Ecrasement",this,Type.FEU,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Ponyta a utilisé Ecrasement");
                if(joueur.lancerPiece()) {
                    joueur.appliquerDegatsAttaque(40);
                }
                else{
                    joueur.appliquerDegatsAttaque(10);
                }
            }
        });
    }
}
