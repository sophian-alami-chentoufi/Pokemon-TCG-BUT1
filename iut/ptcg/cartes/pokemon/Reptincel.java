package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public class Reptincel extends CartePokemonEvolution {
    public Reptincel() {
        super(
                "Reptincel",
                "TEU013",
                90,
                Type.FEU,
                Type.EAU,
                null,
                2,
                "Salamèche",
                1);

        ajouterAttaque(new Attaque("Crocs Feu",this,Type.FEU,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Reptincel a utilisé Crocs Feu");
                joueur.getAdversaire().getPokemonActif().setBrule(true);
                joueur.appliquerDegatsAttaque(30);
                if(joueur.getAdversaire().getPokemonActif().estBrule()) {
                    joueur.log(joueur.getAdversaire().getPokemonActif().getCartePokemon().getNom() + " est maintenant brulé");
                }
            }
        });
    }
}
