package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public class Loupio extends CartePokemonBase {
    public Loupio() {
        super(
                "Loupio",
                "CES049",
                60,
                Type.ELECTRIQUE,
                Type.COMBAT,
                Type.METAL,
                1);

        //Méthode ajouté
        ajouterAttaque(new Attaque("Ecras Face",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Loupio a utilisé Ecras Face");
                joueur.appliquerDegatsAttaque(10);
            }
        });

        //Méthode ajouté
        ajouterAttaque(new Attaque("Etincelle",this,Type.ELECTRIQUE,1,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Loupio a utilisé Etincelle");
                joueur.appliquerDegatsAttaque(10);
                List<String> choixPossibles = new ArrayList();
                for(Pokemon p: joueur.getAdversaire().getPokemonDeBanc()) {
                    choixPossibles.add(p.getCartePokemon().getMessage());
                }
                for(int i = 0; i<2; i++) {
                    if(!choixPossibles.isEmpty()) {
                        String choix = joueur.choisir("Choisissez un pokemon de banc", choixPossibles, null, false);
                        choixPossibles.remove(choix);
                        Carte c = Carte.get(Utils.getArgument(choix));
                        Pokemon p = joueur.getAdversaire().getPokemon(c);
                        p.ajouterDegats(10);
                        choixPossibles.remove(choix);
                    }
                }
            }
        });



    }
}
