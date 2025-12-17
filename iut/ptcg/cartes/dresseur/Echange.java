package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;

public class Echange extends CarteObjet {
    public Echange() {
        super("Échange", "CES147");
    }
     @Override
    public void executerEffet(Joueur joueur) {
         ArrayList<String> choixPossibles = new ArrayList<>();
         for(Pokemon p : joueur.getPokemonDeBanc()){
             choixPossibles.add(p.getCartePokemon().getMessage());
         }
         if(!choixPossibles.isEmpty()) {
             String choix = joueur.choisir("Veuillez choisir le nouveau pokemon actif", choixPossibles, null, false);
             Carte c = Carte.get(Utils.getArgument(choix));
             Pokemon pokemonChoisis = joueur.getPokemon(c);
             Pokemon ancienActif = joueur.getPokemonActif();
             joueur.setPokemonActif(pokemonChoisis);
             joueur.setPokemonBanc(ancienActif, joueur.getBanc().indexOf(pokemonChoisis));
         }
         else{
             joueur.log("Vous n'avez aucun pokemon dans votre banc");
         }
    }
}
