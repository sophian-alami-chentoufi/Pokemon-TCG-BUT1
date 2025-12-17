package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class Lanturn extends CartePokemonEvolution {
    private boolean talentUtilise = false;
    public Lanturn() {
        super(
                "Lanturn",
                "CES050",
                110,
                Type.ELECTRIQUE,
                Type.COMBAT,
                Type.METAL,
                2,
                "Loupio",
                1);

        //Méthode ajouté
        ajouterAttaque(new Attaque("Frap'Eclair",this,Type.ELECTRIQUE,2,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Lanturn a utilisé Frap'Eclair");
                List<Bouton> buttons = new ArrayList<>();
                buttons.add(new Bouton("Oui", "OUI"));
                buttons.add(new Bouton("Non", "NON"));

                String choix = joueur.choisir("Défausser toutes les énergies électrique ?",null,buttons,false);
                if(choix.equals("OUI")) {
                    joueur.appliquerDegatsAttaque(140);
                    List<Carte> cartes = new ArrayList<>(joueur.getPokemonActif().getCartes());
                    for(Carte carte : cartes) {
                        if(carte.getTypeEnergie() == Type.ELECTRIQUE) {
                            joueur.addDefausse(carte);
                            joueur.getPokemonActif().removeCarte(carte);
                        }
                    }
                }
                else{
                    joueur.appliquerDegatsAttaque(70);
                }

            }
        });

    }

    //Méthode ajouté
    @Override
    public void setTalentUtilise(boolean b){
        talentUtilise=b;
    }

    //Méthode ajouté
    @Override
    public boolean possedeTalent(){return true;}

    //Méthode ajouté
    @Override
    public void executerTalent(Joueur joueur) {
        //Si le talent n'a pas été utilisé
        if (!talentUtilise) {
            //On liste les pokemons en jeu
            List<Pokemon> pokemonsEnJeu = new ArrayList<>(joueur.getPokemonDeBanc());
            pokemonsEnJeu.add(joueur.getPokemonActif());


            //On liste tous les pokemons KO parmis les pokemons en jeu
            List<String> idPokemonsKo = new ArrayList<>();
            for (Pokemon p : pokemonsEnJeu) {
                if (p.estKO()) {
                    idPokemonsKo.add(p.getCartePokemon().getMessage());
                }
            }


            //S'il y a des pokemons KO
            if (!idPokemonsKo.isEmpty()) {
                joueur.log("Talent Passif activé ! Source d'Énergie");
                Pokemon p = joueur.getPokemon(this);


                //On demande au joueur de choisir le pokemons KO a qui récupérer l'energie (au cas ou il y a plusieurs pokemon KO)
                String choixPokemonKo = joueur.choisir("Choisissez le pokemon KO a qui récupérer une energie", idPokemonsKo, null, true);
                //S'il ne veut rien faire on passe
                if (choixPokemonKo.equals("")) {
                    return;
                }
                //On récupère le pokemon KO choisis par le joueur
                Pokemon pokemonKo = joueur.getPokemon(Carte.get(Utils.getArgument(choixPokemonKo)));


                //Puis on liste toutes les énergies qu'il possède
                List<String> idEnergiesDuPokemonKo = new ArrayList<>();
                for (Carte c : pokemonKo.getCartes()) {
                    if (c.estEnergie()) {
                        idEnergiesDuPokemonKo.add(c.getMessage());
                    }
                }
                if(!idEnergiesDuPokemonKo.isEmpty()) {
                    //On demande au joueur de choisir l'energie a récupérer
                    String choixEnergie = joueur.choisir("Choisissez l'energie a récupérer de " + pokemonKo.getCartePokemon().getNom() + " que vous allez attacher au Lanturn a l'emplacement BANC:" + joueur.getPokemonDeBanc().indexOf(p), idEnergiesDuPokemonKo, null, false);
                    //On récupère la carte de l'energie choisis
                    Carte energieChoisis = Carte.get(Utils.getArgument(choixEnergie));


                    //On lui attache l'energie et on le retire du pokemon KO
                    p.addCarte(energieChoisis);
                    pokemonKo.removeCarte(energieChoisis);
                }
            }
        }
        talentUtilise = true;
    }

}
