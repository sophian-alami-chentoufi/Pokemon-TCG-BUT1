package fr.umontpellier.iut.ptcg.cartes.pokemon;

import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;

public abstract class CartePokemonBase extends CartePokemon {
    public CartePokemonBase(
    String nom,
    String code,
    int pv,
    Type type,
    Type faiblesse,
    Type resistance,
    int coutRetraite) {
        super(nom, code, pv, type, faiblesse, resistance, coutRetraite);
    }
    
    @Override
    public boolean peutJouer(Joueur joueur) {
        // Si il y a au moins un emplacement vide sur le banc 
        return !joueur.getEmplacementsDisponibles().isEmpty();
    }
    
    @Override
    public void jouer(Joueur joueur) {
        // Si le joueur n'a pas de Pokémon actif, on le met en actif
        if (joueur.getPokemonActif() == null) {
            Pokemon p = new Pokemon(this);
            p.setJoueCeTour(true);
            joueur.setPokemonActif(p);
        } else {
            
            // Récupérer les emplacements disponibles sur le banc
            List<String> emplacementsDisponibles = joueur.getEmplacementsDisponibles();
            
            // Si le banc est plein, afficher un message d'erreur
            if (emplacementsDisponibles.isEmpty()) {
                joueur.log("Le banc est plein, impossible d'ajouter un autre Pokémon.");
                return;
            }
            
            // Demander au joueur de choisir un emplacement sur le banc
            String choix = joueur.choisir(
            "Choisissez un emplacement libre sur le banc pour poser votre Pokémon",
            emplacementsDisponibles,
            null,
            false
            );
            
            
            int index = Integer.parseInt(choix.replace("BANC:", "")); //  l'indice de l'emplacement choisi
            
            Pokemon p = new Pokemon((CartePokemon) this);
            joueur.getBanc().set(index, p);
            p.setJoueCeTour(true);
            
            joueur.getMain().remove(this);  // Retirer la carte de la main du joueur
            joueur.log(getMessage() + " a été placé sur l'emplacement " + (index) + " du banc."); // Afficher un message de confirmation
        }
    }
    
    @Override
    public int getRangComparaison() {
        return 0;
    }
    
    @Override
    public boolean estPokemonDeBase() {
        return true;
    }
}

