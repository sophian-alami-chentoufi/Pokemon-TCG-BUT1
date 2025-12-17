package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

import static java.rmi.server.LogStream.log;

public class Fulguris extends CartePokemonBase {
    public Fulguris() {
        super(
                "Fulguris",
                "UNM068",
                120,
                Type.ELECTRIQUE,
                Type.COMBAT,
                Type.METAL,
                1);

        ajouterAttaque(new Attaque("Bourrasque Fulgurante",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Fulguris a utilisé Bourrasque Fulgurante");
                boolean possedeBoreas = false;
                for(Pokemon p : joueur.getPokemonDeBanc()){
                    if(p.getCartePokemon().getNom().equals("Boréas")){
                        possedeBoreas = true;
                        break;
                    }
                }
                if(possedeBoreas){
                    joueur.appliquerDegatsAttaque(70);
                }
                else{
                    joueur.appliquerDegatsAttaque(20);
                }
            }
        });

        ajouterAttaque(new Attaque("Tonnerre Déchaîné",this,Type.ELECTRIQUE,2,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Fulguris a utilisé Tonnerre Déchaîné");
                joueur.appliquerDegatsAttaque(120);
                List<String> choixPossibles = new ArrayList();
                for(Pokemon p : joueur.getPokemonDeBanc()){
                    choixPossibles.add(p.getCartePokemon().getMessage());
                }
                if(choixPossibles.isEmpty()){
                    log("");
                }
                else {
                    String choix = joueur.choisir("Veuillez choisir un pokemon de votre banc", choixPossibles, null, false);
                    Carte c = Carte.get(Utils.getArgument(choix));
                    Pokemon p = joueur.getPokemon(c);
                    p.ajouterDegats(40);
                }
            }
        });
    }
}
