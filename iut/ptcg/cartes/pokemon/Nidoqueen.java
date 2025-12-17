package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

/**
 * Remarque : Étant donné qu'il n'y a pas de Pokémon GX ou EX parmi les cartes
 * programmées dans ce projet, le texte descriptif du talent "Appel de la
 * Souveraine" peut être simplifié ainsi :
 * 
 * Une seule fois pendant votre tour (avant votre attaque), vous pouvez chercher
 * dans votre deck un Pokémon, le montrer, puis l'ajouter à votre main. Mélangez
 * ensuite votre deck.
 */
public class Nidoqueen extends CartePokemonEvolution {
    private boolean talentUtilise = false;
    public Nidoqueen() {
        super(
                "Nidoqueen",
                "TEU056",
                160,
                Type.PSY,
                Type.PSY,
                null,
                3,
                "Nidorina",
                2);

        ajouterAttaque(new Attaque("Lasso Puissant",this,Type.INCOLORE,3) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Nidoqueen a utilisé Lasso Puissant");
                joueur.appliquerDegatsAttaque(10+(50*joueur.getPokemonEvolutifBanc().size()));
            }
        });
    }

    //Méthode ajouté
    @Override
    public boolean possedeTalent(){return true;}

    //Méthode ajouté
    @Override
    public void setTalentUtilise(boolean b){
        talentUtilise=b;
    }

    //Méthode ajouté
    @Override
    public void executerTalent(Joueur joueur){
        if(!talentUtilise && !joueur.getPioche().isEmpty()){
            List<Bouton> boutons = new ArrayList<>();
            for(Carte c : joueur.getPioche()){
                if(c.estPokemonDeBase() || c.estPokemonEvolutif()){
                    boutons.add(new Bouton(c.getNom(),c.getMessage()));
                }
            }
            if(!boutons.isEmpty()) {
                joueur.log("Talent ! Vous avez utilisé Appel de la Souveraine");
                String choix = joueur.choisir("Choisissez un pokemon a ajouter a votre main", null, boutons, false);
                Carte c = Carte.get(Utils.getArgument(choix));
                joueur.addMain(c);
                joueur.removePioche(c);
                talentUtilise = true;
            }
        }
    }
}
