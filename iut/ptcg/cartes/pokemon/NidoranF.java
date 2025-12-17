package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class NidoranF extends CartePokemonBase {

    public NidoranF() {
        super(
                "Nidoran♀",
                "TEU054",
                60,
                Type.PSY,
                Type.PSY,
                null,
                1);

        ajouterAttaque(new Attaque("Appel à la famille",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Nidoran♀ a utilisé Appel a la famille");
                List<Bouton> boutons = new ArrayList<>();
                for(Carte c : joueur.getPioche()){
                    if(c.estPokemonDeBase()){
                        boutons.add(new Bouton(c.getNom(),c.getMessage()));
                    }
                }
                if(!boutons.isEmpty()){
                    String choix = joueur.choisir("Choisissez un pokemon de base", null, boutons, false);
                    Carte c = Carte.get(Utils.getArgument(choix));
                    joueur.setCarteEnJeu(c);
                    c.jouer(joueur);
                    joueur.setCarteEnJeu(null);
                    joueur.removePioche(c);
                    joueur.melangerPioche();
                }
            }
        });


        ajouterAttaque(new Attaque("Griffe",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Nidoran♀ a utilisé Griffe");
                joueur.appliquerDegatsAttaque(20);
            }
        });
    }
}
