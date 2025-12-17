package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class CommunicationPokemon extends CarteObjet {
    public CommunicationPokemon() {
        super("Communication Pokémon", "TEU152");
    }
     @Override
    public void executerEffet(Joueur joueur) {
         List<String> pokemonsMain = new ArrayList<>();
         for(Carte carte : joueur.getMain()){
             if(carte.estPokemonEvolutif() || carte.estPokemonDeBase()){
                 pokemonsMain.add(carte.getMessage());
             }
         }
         if(pokemonsMain.isEmpty()){
             joueur.log("Vous n'avez aucun pokemon dans votre main");
             return;
         }
         String choixMain = joueur.choisir("Choisissez un pokemon de votre main",pokemonsMain,null,false);
         Carte pokemonChoisis = Carte.get(Utils.getArgument(choixMain));
         joueur.log("Vous avez placé "+pokemonChoisis.getNom()+" dans votre deck");
         joueur.removeMain(pokemonChoisis);
         joueur.addPioche(pokemonChoisis);

         List<Bouton> boutons = new ArrayList<>();
         for(Carte c : joueur.getPioche()){
             if(c.estPokemonDeBase() || c.estPokemonEvolutif()){
                 boutons.add(new Bouton(c.getNom(),c.getMessage()));
             }
         }
         if(boutons.isEmpty()){
             joueur.log("Vous n'avez aucun pokemon dans votre deck");
             return;
         }
         String choixDeck = joueur.choisir("Choisissez un pokemon de votre deck",null,boutons,false);
         Carte carte = Carte.get(Utils.getArgument(choixDeck));
         joueur.log("Vous avez choisis "+carte.getNom());
         joueur.removePioche(carte);
         joueur.addMain(carte);
         joueur.melangerPioche();

    }
}
