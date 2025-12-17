package fr.umontpellier.iut.ptcg.cartes.pokemon;

import java.util.ArrayList;
import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

public abstract class CartePokemonEvolution extends CartePokemon {
    /**
    * Niveau d'évolution de la carte (1 pour les pokémon qui sont une évolution
    * d'un pokémon de base, 2 pour ceux qui sont des évolutions d'un pokémon de
    * niveau 1).
    * 
    * Cet attribut n'est utilisé que pour trier les cartes dans la main du joueur.
    */
    private int niveau;
    /**
    * Nom du pokémon dont cette carte est l'évolution
    * (ex: "Minidraco" pour la carte "Draco")
    */
    private String evolutionDe;
    
    public CartePokemonEvolution(
    String nom,
    String code,
    int pv,
    Type type,
    Type faiblesse,
    Type resistance,
    int coutRetraite,
    String evolutionDe,
    int niveau) {
        super(nom, code, pv, type, faiblesse, resistance, coutRetraite);
        this.evolutionDe = evolutionDe;
        this.niveau = niveau;
    }
    
    @Override
    public boolean peutJouer(Joueur joueur) {
        // Si le tour est le tour 1
        if(joueur.getJeu().getCompteurTour() == 1) {
            return false;
        }

        // Si le joueur a un pokemon actif 
        if(this.evolutionDe.equals(joueur.getPokemonActif().getCartePokemon().getNom()) && !joueur.getPokemonActif().aEteJoueCeTour()) {
            return true;
            
        }
        // Si le joueur un pokemon de banc
        for(Pokemon p : joueur.getPokemonDeBanc()) {
            if(!joueur.getPokemonDeBanc().isEmpty() && this.evolutionDe.equals(p.getCartePokemon().getNom()) && !p.aEteJoueCeTour()) {
                return true;
            }

        }
        // Si le pokemon a déja évoluer 1 fois 

        
        return false;
        
    }
    @Override
    public void jouer(Joueur joueur) {
        
        List<String> pokemonEligibleEvoltution = new ArrayList<>();
        if(this.evolutionDe.equals(joueur.getPokemonActif().getCartePokemon().getNom())) {
            pokemonEligibleEvoltution.add(joueur.getPokemonActif().getCartePokemon().getMessage());
            
            
        }
        for(Pokemon p : joueur.getPokemonDeBanc()) {
            if(this.evolutionDe.equals(p.getCartePokemon().getNom())) {
                pokemonEligibleEvoltution.add(p.getCartePokemon().getMessage());
            }
            
        }
        
        String choix = joueur.choisir(
        "Choisissez un Pokémon à faire évoluer",
        pokemonEligibleEvoltution,
        null,
        false
        );
        
        String id = Utils.getArgument(choix);
        Carte carte = Carte.get(id);
        Pokemon p = joueur.getPokemon(carte);
        p.evoluer(this);
        p.setJoueCeTour(true);
        //Quand un pokémon évolue, il perd tout les effets négatif (comme la brulure, confusion, empoisonnement...). Dans notre cas, c'est la brulure
        if(p.estBrule()){
            joueur.log(p.getCartePokemon().getNom()+" n'est plus brulé du a l'évolution");
        }
        p.setBrule(false);


        
        
        
        
        
        
    }
    
    
    
    
    @Override
    public boolean estPokemonEvolutif() {
        return true;
    }
    
    @Override
    public int getRangComparaison() {
        return niveau;
    }
}
