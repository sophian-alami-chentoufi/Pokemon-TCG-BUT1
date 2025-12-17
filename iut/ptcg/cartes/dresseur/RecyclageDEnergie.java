package fr.umontpellier.iut.ptcg.cartes.dresseur;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

import java.util.ArrayList;
import java.util.List;

public class RecyclageDEnergie extends CarteObjet {
    public RecyclageDEnergie() {
        super("Recyclage d'Énergie", "CES128");
    }
     @Override
    public void executerEffet(Joueur joueur) {
         List<Bouton> boutons = new ArrayList<>();
         boutons.add(new Bouton("MAIN","MAIN"));
         boutons.add(new Bouton("DECK","DECK"));
         String choix = joueur.choisir("Que choisissez vous ?",null,boutons,true);
         if(!choix.isEmpty()) {


             if (choix.equals("MAIN")) {
                 List<Bouton> bouton1 = new ArrayList<>();
                 for (Carte carte : joueur.getDefausse()) {
                     if (carte.estEnergie()) {
                         bouton1.add(new Bouton(carte.getNom(), carte.getMessage()));
                     }
                 }
                 if (!bouton1.isEmpty()) {
                     String choix1 = joueur.choisir("Choisissez la carte énergie a récupérer", null, bouton1, true);
                     if (!choix1.isEmpty()) {
                         Carte c = Carte.get(Utils.getArgument(choix1));
                         joueur.addMain(c);
                         joueur.removeDefausse(c);
                     }
                 }
                 else {
                     joueur.log("Vous n'avez pas d'énergies dans votre pile de défausse");
                 }
             }



             else {
                 for (int i = 0; i < 3; i++) {
                     List<Bouton> bouton2 = new ArrayList<>();
                     for (Carte carte : joueur.getDefausse()) {
                         if (carte.estEnergie()) {
                             bouton2.add(new Bouton(carte.getNom(), carte.getMessage()));
                         }
                     }
                     if(!bouton2.isEmpty()) {
                         String choix2 = joueur.choisir("Choisissez 3 énergies", null, bouton2, true);
                         if (!choix2.isEmpty()) {
                             Carte c = Carte.get(Utils.getArgument(choix2));
                             joueur.removeDefausse(c);
                             joueur.addPioche(c);
                         }
                         else {
                             joueur.log("Vous passez");
                             break;
                         }
                     }
                     else{
                         joueur.log("Vous n'avez plus d'énergies dans votre pile de défausse");
                         break;
                     }
                 }
                 joueur.melangerPioche();
             }


         }
    }
}
