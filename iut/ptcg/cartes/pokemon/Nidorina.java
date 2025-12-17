package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class Nidorina extends CartePokemonEvolution {
    public Nidorina() {
        super(
                "Nidorina",
                "TEU055",
                90,
                Type.PSY,
                Type.PSY,
                null,
                2,
                "Nidoran♀",
                1);

        ajouterAttaque(new Attaque("Sauvetage Familiale",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Nidorina a utilisé Sauvetage Familiale");
                ArrayList<Bouton> boutons = new ArrayList();
                for(Carte c: joueur.getDefausse()){
                    if(c.getTypePokemon()!=null && c.getTypePokemon().equals(Type.PSY)){
                        boutons.add(new Bouton(c.getNom(),c.getMessage()));
                    }
                }
                for(int i = 0; i<5; i++){
                    if(!boutons.isEmpty()) {
                        String choix = joueur.choisir("Choisissez un pokemon Psy de votre pile de défausse", null, boutons, false);
                        Carte c = Carte.get(Utils.getArgument(choix));
                        joueur.removeDefausse(c);
                        joueur.addPioche(c);
                        Bouton b = new Bouton(c.getNom(),c.getMessage());
                        boutons.remove(b);
                    }
                }
                joueur.melangerPioche();
            }
        });

        ajouterAttaque(new Attaque("Morsure",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Nidorina a utilisé Morsure");
                joueur.appliquerDegatsAttaque(30);
            }
        });
    }
}
