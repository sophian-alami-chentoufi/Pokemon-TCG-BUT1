package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;

public class Salameche extends CartePokemonBase {
    public Salameche() {
        super(
                "Salamèche",
                "TEU012",
                70,
                Type.FEU,
                Type.EAU,
                null,
                1);

        ajouterAttaque(new Attaque("Flammèche",this,Type.FEU,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Salameche a utilisé Flammèche");
                joueur.appliquerDegatsAttaque(30);
                ArrayList<String> choixPossibles = new ArrayList();
                for(Carte c : joueur.getPokemonActif().getCartes()){
                    if(c.estEnergie()){
                        choixPossibles.add(c.getMessage());
                    }
                }
                String choix = joueur.choisir("Veuillez choisir une energie",choixPossibles,null,false);
                Carte carte = Carte.get(Utils.getArgument(choix));
                joueur.addDefausse(carte);
                joueur.getPokemonActif().removeCarte(carte);
            }
        });
    }
}
