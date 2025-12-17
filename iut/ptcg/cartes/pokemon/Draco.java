package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;

import java.util.ArrayList;
import java.util.List;

public class Draco extends CartePokemonEvolution {
    public Draco() {
        super(
                "Draco",
                "UNM150",
                100,
                Type.DRAGON,
                Type.FEE,
                null,
                2,
                "Minidraco",
                2);

        ajouterAttaque(new Attaque("Queue Battoir",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Draco a utilisé Queue Battoir");
                joueur.appliquerDegatsAttaque(20);
            }
        });

        ajouterAttaque(new Attaque("Siphon Destructeur",this,Type.EAU,1,Type.ELECTRIQUE,1,Type.INCOLORE,2) {
            @Override
            //Explication du code
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Draco a utilisé Siphon Destructeur");
                joueur.appliquerDegatsAttaque(70);
                //J'inflige 70 PV
                List<String> choixPossibles = new ArrayList();
                //Je crée une ArrayList de String qui va contenir tout mes choix possibles
                for(Carte c : joueur.getAdversaire().getPokemonActif().getCartes()){
                    if(c.getTypeEnergie()!=null){
                        choixPossibles.add(c.getMessage());
                    }
                }
                //Pour chaque carte présent dans la pile de carte du pokemon actif de l'adversaire,
                //-Si la carte est bien une energie, enregistrer son "message" dans la liste de choix possibles
                String choix = joueur.choisir("Choisissez une energie a defausser",choixPossibles,null,false);
                //On demande au joueur de chooisir l'energie a defausser parmi les energies attaché au pokemon actif de l'adversaire
                if(!choix.isEmpty()){
                    Carte c = Carte.get(Utils.getArgument(choix));
                    joueur.getAdversaire().addDefausse(c);
                    joueur.getAdversaire().getPokemonActif().removeCarte(c);
                }
                //Si le pokemon actif de l'adversaire a des d'énergies attachés, lui deffausser l'energie
            }
        });
    }
}
