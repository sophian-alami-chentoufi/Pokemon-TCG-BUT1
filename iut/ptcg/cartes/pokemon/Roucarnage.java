package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public class Roucarnage extends CartePokemonEvolution {
    public Roucarnage() {
        super(
                "Roucarnage",
                "TEU124",
                130,
                Type.INCOLORE,
                Type.ELECTRIQUE,
                Type.COMBAT,
                0,
                "Roucoups",
                2);

        ajouterAttaque(new Attaque("Cyclone",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Roucarnage a utilisé Cyclone");
                joueur.appliquerDegatsAttaque(60);

                ArrayList<String> choixPossibles = new ArrayList<>();
                for(Pokemon p : joueur.getAdversaire().getPokemonDeBanc()){
                    choixPossibles.add(p.getCartePokemon().getMessage());
                }
                if(!choixPossibles.isEmpty()) {
                    String choix = joueur.choisir("Veuillez choisir le nouveau pokemon actif",choixPossibles,null,false);
                    Carte c = Carte.get(Utils.getArgument(choix));
                    Pokemon pokemonChoisis = joueur.getAdversaire().getPokemon(c);
                    Pokemon ancienActif = joueur.getAdversaire().getPokemonActif();
                    joueur.getAdversaire().setPokemonActif(pokemonChoisis);
                    joueur.getAdversaire().setPokemonBanc(ancienActif,joueur.getAdversaire().getBanc().indexOf(pokemonChoisis));
                }
            }
        });

        ajouterAttaque(new Attaque("Orage Virevoltant", this, Type.INCOLORE, 3) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Roucarnage a utilisé Orage Virevoltant");

                List<Carte> cartesAEnlever = new ArrayList<>(joueur.getAdversaire().getPokemonActif().getCartes());
                for (Carte carte : cartesAEnlever) {
                    joueur.getAdversaire().addMain(carte);
                }
                joueur.getAdversaire().getPokemonActif().getCartes().clear();
                joueur.getAdversaire().setPokemonActif(null);
                ArrayList<String> choixPossibles = new ArrayList<>();
                for (Pokemon p : joueur.getAdversaire().getPokemonDeBanc()) {
                    if (p != null) {
                        choixPossibles.add(p.getCartePokemon().getMessage());
                    }
                }

                if (!choixPossibles.isEmpty()) {
                    String choix = joueur.choisir("Veuillez choisir le nouveau Pokémon actif", choixPossibles, null, false);
                    Carte carteChoisie = Carte.get(Utils.getArgument(choix));
                    Pokemon nouveauActif = joueur.getAdversaire().getPokemon(carteChoisie);

                    if (nouveauActif != null) {
                        int index = joueur.getAdversaire().getBanc().indexOf(nouveauActif);
                        joueur.getAdversaire().setPokemonActif(nouveauActif);
                        joueur.getAdversaire().setPokemonBanc(null, index);
                    }
                }
                else {
                    joueur.getAdversaire().setPokemonActif(null);
                }
            }
        });
    }
}
