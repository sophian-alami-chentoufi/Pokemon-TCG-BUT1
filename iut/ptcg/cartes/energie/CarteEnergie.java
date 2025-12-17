package fr.umontpellier.iut.ptcg.cartes.energie;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public abstract class CarteEnergie extends Carte {
    private final Type type;

    public CarteEnergie(String nom, String code, Type type) {
        super(nom, code);
        this.type = type;
    }


    //Méthode modifié
    @Override
    public boolean peutJouer(Joueur joueur) {
        return !joueur.getaJoueEnergie();
    }


    //Méthode modifié
    @Override
    public void jouer(Joueur joueur) {
        List<String> choixPossibles = new ArrayList<>();
        List<Pokemon> pokemonPossibles = new ArrayList<>(joueur.getPokemonDeBanc());
        pokemonPossibles.add(joueur.getPokemonActif());
        for(Pokemon p :pokemonPossibles){
            choixPossibles.add(p.getCartePokemon().getMessage());
        }
        String choix = joueur.choisir("Choisissez un pokemon a qui attacher l'énergie",choixPossibles,null,false);
        String id = Utils.getArgument(choix);
        Carte carte = Carte.get(id);
        Pokemon p = joueur.getPokemon(carte);
        p.addCarte(this);
        joueur.setaJoueEnergie(true);
    }

    @Override
    public Type getTypeEnergie() {
        return type;
    }

    @Override
    public int getRangComparaison() {
        return 5;
    }

    @Override
    public String toHTML() {
        return "<span class=\"card\">Énergie %s</span>".formatted(type.toHTML());
    }

    //Méthode ajouté
    @Override
    public boolean estEnergie() {
        return true;
    }
}
