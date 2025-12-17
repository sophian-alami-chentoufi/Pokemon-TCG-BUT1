package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;


public class Galopa extends CartePokemonEvolution {
    public Galopa() {
        super(
                "Galopa",
                "TEU018",
                100,
                Type.FEU,
                Type.EAU,
                null,
                1,
                "Ponyta",
                1);

        ajouterAttaque(new Attaque("Flammes Calcinantes",this,Type.FEU,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Galopa a utilisé Flammes Calcinantes");
                joueur.getAdversaire().getPokemonActif().setBrule(true);
                joueur.appliquerDegatsAttaque(20);
                if(joueur.getAdversaire().getPokemonActif().estBrule()) {
                    joueur.log(joueur.getAdversaire().getPokemonActif().getCartePokemon().getNom() + " est maintenant brulé");
                }
            }
        });

        ajouterAttaque(new Attaque("Hâte",this,Type.FEU,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Galopa a utilisé Hâte");
                joueur.appliquerDegatsAttaque(60);
                if(joueur.lancerPiece()){
                    joueur.log("Vous éviterez tout les effets ainsi que les dégats jusqu'au prochain tour de votre adversaire");
                    joueur.getPokemonActif().setDegatsEvite(true);
                }
            }
        });
    }
}
