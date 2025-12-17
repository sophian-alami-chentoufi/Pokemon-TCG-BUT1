package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class Roucoups extends CartePokemonEvolution {
    private boolean talentUtilise = false;
    public Roucoups() {
        super(
                "Roucoups",
                "TEU123",
                60,
                Type.INCOLORE,
                Type.ELECTRIQUE,
                Type.COMBAT,
                1,
                "Roucool",
                1);

        ajouterAttaque(new Attaque("Tornade",this,Type.INCOLORE,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Roucoups a utilisé Tornade");
                joueur.appliquerDegatsAttaque(30);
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
        if(!talentUtilise && joueur.getPioche().size()>1){
            joueur.log("Talent ! Vous avez utilisé Courrier Aérien");
            List<Bouton> boutons = new ArrayList<>();
            List<Carte> choixPossibles = new ArrayList<>();
            for(int i = 0; i<2; i++){
                choixPossibles.add(joueur.getPioche().get(i));
                boutons.add(new Bouton(choixPossibles.get(i).getNom(),choixPossibles.get(i).getMessage()));
            }
            String choix = joueur.choisir("Veuillez choisir la carte a ajouter a votre main",null,boutons,false);
            Carte carteChoisis = Carte.get(Utils.getArgument(choix));
            joueur.addMain(carteChoisis);
            joueur.removePioche(carteChoisis);
            Carte c = joueur.getPioche().get(0);
            joueur.addFinPioche(c);
            joueur.removePioche(c);
            talentUtilise = true;
        }

    }
}
