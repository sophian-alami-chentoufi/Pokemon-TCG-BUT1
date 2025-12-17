package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public class Dracolosse extends CartePokemonEvolution {
    //Attribut ajouté
    private boolean talentUtilise = false;
    public Dracolosse() {
        super(
                "Dracolosse",
                "UNM151",
                160,
                Type.DRAGON,
                Type.FEE,
                null,
                2,
                "Draco",
                2);

        ajouterAttaque(new Attaque("Impact du Dragon",this,Type.EAU,1,Type.ELECTRIQUE,1,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Dracolosse a utilisé Impact Du Dragon");
                joueur.appliquerDegatsAttaque(170);
                List<String> choixPossibles = new ArrayList();
                for(Carte c : joueur.getPokemonActif().getCartes()){
                    if(c.getTypeEnergie()!=null){
                        choixPossibles.add(c.getMessage());
                    }
                }
                for(int i = 0; i<3; i++) {
                    String choix = joueur.choisir("Choisissez une energie a defausser", choixPossibles, null, false);
                    choixPossibles.remove(choix);
                    Carte c = Carte.get(Utils.getArgument(choix));
                    joueur.addDefausse(c);
                    joueur.getPokemonActif().removeCarte(c);
                }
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
        if(!talentUtilise){
            List<String> energiesPossibles = new ArrayList();
            for(Carte c : joueur.getMain()){
                if(c.estEnergie() && (c.getTypeEnergie().equals(Type.EAU) || c.getTypeEnergie().equals(Type.ELECTRIQUE))){
                    energiesPossibles.add(c.getMessage());
                }
            }
            if(!energiesPossibles.isEmpty()) {
                joueur.log("Talent ! Vous avez utilisé Charge Ouragan");
                List<Pokemon> pokemonsEnJeu = new ArrayList(joueur.getPokemonDeBanc());
                pokemonsEnJeu.add(joueur.getPokemonActif());
                List<String> idPokemonsEnJeu = new ArrayList();
                for (Pokemon p : pokemonsEnJeu) {
                    idPokemonsEnJeu.add(p.getCartePokemon().getMessage());
                }

                for (int i = 0; i < 2; i++) {
                    String choixEnergie = joueur.choisir("Choisissez une energie Eau ou Electrique a attacher", energiesPossibles, null, true);
                    if (choixEnergie.equals("")) {
                        talentUtilise = true;
                        return;
                    }
                    Carte energieChoisis = Carte.get(Utils.getArgument(choixEnergie));
                    joueur.setCarteEnJeu(energieChoisis);
                    joueur.removeMain(energieChoisis);
                    String choixPokemon = joueur.choisir("Choisissez a qui attacher l'" + energieChoisis.getNom(), idPokemonsEnJeu, null, false);
                    Pokemon pokemonChoisis = joueur.getPokemon(Carte.get(Utils.getArgument(choixPokemon)));
                    pokemonChoisis.addCarte(energieChoisis);
                    joueur.setCarteEnJeu(null);
                    energiesPossibles.remove(choixEnergie);
                }
                talentUtilise = true;
            }
        }

    }
}
