package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;

public class Minidraco extends CartePokemonBase {
    public Minidraco() {
        super(
                "Minidraco",
                "UNM148",
                60,
                Type.DRAGON,
                Type.FEE,
                null,
                2);

        ajouterAttaque(new Attaque("Saut",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Minidraco a utilisé Saut");
                if(joueur.lancerPiece()){
                    joueur.appliquerDegatsAttaque(40);
                }
                else{
                    joueur.appliquerDegatsAttaque(10);
                }
            }
        });
    }

    @Override
    //Méthode ajouté
    public boolean executerTalentMinidraco(Joueur joueur) {
        Pokemon p = joueur.getPokemon(this);
        for(Carte c : p.getCartes()){
            if(c.estEnergie() && c.getTypeEnergie().equals(Type.EAU)){
                return true;
            }
        }
        return false;
    }
}
