    package fr.umontpellier.iut.ptcg.cartes.dresseur;
    
    import java.util.ArrayList;
    import java.util.List;
    
    import fr.umontpellier.iut.ptcg.Joueur;
    import fr.umontpellier.iut.ptcg.cartes.Carte;
    import fr.umontpellier.iut.ui.gui.Bouton;
    import fr.umontpellier.iut.ui.Utils;
    
    public class Pecheur extends CarteSupporter {
        public Pecheur() {
            super("Pêcheur", "CES130");
        }
        @Override
        public void executerEffet(Joueur joueur) {
            List<Bouton> boutons = new ArrayList<>();
            
            for (Carte carte : joueur.getDefausse()) {
                if (carte.estEnergie()) {
                    boutons.add(new Bouton(carte.getNom(), carte.getMessage()));
                }
            }
            
            if (boutons.isEmpty()) {
                joueur.log("Aucune énergie de base dans la défausse.");
                return;
            }
            
            for (int i = 0; i < 4 && !boutons.isEmpty(); i++) {
                String choix = joueur.choisir("Choisissez une énergie de base à récupérer (ou passez)", null, boutons, true);
                if (choix.isEmpty()) break;
                
                Carte c = Carte.get(Utils.getArgument(choix));
                joueur.addMain(c);
                joueur.removeDefausse(c);
                boutons.removeIf(b -> b.valeur().equals(choix));
            }
            
        }
    }
    