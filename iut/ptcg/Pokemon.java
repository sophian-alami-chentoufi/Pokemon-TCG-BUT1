package fr.umontpellier.iut.ptcg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ptcg.cartes.pokemon.CartePokemon;

/**
 * Classe représentant un Pokémon en jeu.
 * <p>
 * Un pokémon est caractérisé par :
 * <ul>
 * <li>une Carte Pokémon qui représente l'espèce du pokémon
 * <li>la liste des cartes qui lui sont associées (cartes pokémon précédentes
 * s'il s'agit d'une évolution, cartes énergie et éventuellement des outils)
 * <li>les variables supplémentaires décrivant son état (dégâts, statuts, etc.)
 * </ul>
 */
public class Pokemon {
    /**
     * La carte Pokémon qui représente l'espèce du pokémon
     */
    private CartePokemon cartePokemon;
    /**
     * La liste des cartes qui sont attachées à ce pokémon
     */
    private final ArrayList<Carte> cartes;
    /**
     * Quantité de dégâts subis par le pokémon
     */
    private int degats;
    /**
     * Indique si le pokémon est actuellement dans l'état "brûlé"
     */
    private boolean estBrule;
    /**
     * Indique si le pokémon a été jouer dans le tour  
     */
    private boolean joueCeTour = false;

    //attribut ajouté
    private boolean degatsSubitAugmente = false;

    //Atribut ajouté
    private boolean degatsEvite = false;

    public Pokemon(CartePokemon cartePokemon) {
        this.cartePokemon = cartePokemon;
        cartes = new ArrayList<>();
        cartes.add(cartePokemon);
        degats = 0;
        estBrule = false;
    }

    public CartePokemon getCartePokemon() {
        return cartePokemon;
    }
    public void evoluer(CartePokemon cartePokemon) {
        // Trouver le pokemon a évoluer 
        this.cartePokemon = cartePokemon;
        this.cartes.add(cartePokemon);
    }
        
    

    /**
     * @return une réprésentation du pokémon au format HTML pour affichage dans
     *         l'inferface graphique
     */
    public String toHTML() {
        return cartePokemon.toHTML();
    }

    public String toString() {
        StringBuilder energieBuilder = new StringBuilder();
        for (Carte c : cartes) {
            if (c.getTypeEnergie() != null) {
                energieBuilder.append(c.getTypeEnergie().asLetter());
            }
        }
        String energieString = energieBuilder.toString();
        if (!energieString.isEmpty()) {
            return cartePokemon.toString() + " [" + energieString + "]";
        }
        return cartePokemon.toString();
    }

    public Map<String, Object> dataMap() {
        List<List<String>> cartesEnergie = new ArrayList<>();
        for (Carte c : cartes) {
            if (c.getTypeEnergie() != null) {
                cartesEnergie.add(List.of(c.getId(), c.getTypeEnergie().asLetter()));
            }
        }

        if(estKO()){
            degats=cartePokemon.getPointsVie();
        }

        return Map.ofEntries(
                Map.entry("pokemonCard", cartePokemon.dataMap()),
                Map.entry("cards", cartes.stream().map(Carte::dataMap).toList()),
                Map.entry("energy", cartesEnergie),
                Map.entry("hp", cartePokemon.getPointsVie() - degats),
                Map.entry("isBurning", estBrule));
    }

    //Méthode ajouté
    public void appliquerDegats(int nbDegats, Joueur joueur){
        if(!degatsEvite) {
            //Si le pokemon qui subit l'attaque n'évite pas les dégats
            if (joueur.getPokemonActif().getCartePokemon().getTypePokemon() == cartePokemon.getFaiblesse()) {
                nbDegats *= 2;
            } else if (joueur.getPokemonActif().getCartePokemon().getTypePokemon() == cartePokemon.getResistance()) {
                nbDegats -= 20;
            }
            if (nbDegats < 0) {
                nbDegats = 0;
            }
            degats += nbDegats;
            //J'applique les dégats de base normalement
            if (degatsSubitAugmente) {
                //Si les dégats subit sont augmenté (autrement dit si le joueur adverse a utilisé un prof Euphorbe), les dégats sont augmenté de 20
                degats += 20;
            }
        }
        else{
            //Sinon il évite la brulure et les dégats (autrement dit, on skip la phase de calcule des dégats)
            joueur.log(getCartePokemon().getNom()+" évite tout les dégats et effets");
            estBrule=false;
        }
        //Je reset mes booléens
        degatsSubitAugmente=false; //--> booléen qui représente si les dégats subit sont augmenté ou non (cas exclusif au Prof Euphorbe)
        degatsEvite=false; //--> booléen qui représente si les dégats et les effets sont évité ou non (cas exclusif a Galopa)
    }

    //Méthode ajouté
    public void setDegatsEvite(boolean b){
        degatsEvite=b;
    }

    //Méthode ajouté
    public void setDegatsSubitAugmente(boolean b){
        degatsSubitAugmente=b;
    }

    //Méthode ajouté
    public void ajouterDegats(int nbDegats) {
        degats+=nbDegats;
    }

    //Méthode ajouté
    public List<Carte> getCartes(){
        return cartes;
    }
    //Méthode ajouté
    public void addCarte(Carte carte) {
        cartes.add(carte);
    }

    //Méthode ajouté
    public void removeCarte(Carte carte) {
        cartes.remove(carte);
    }

    //Méthode ajouté
    public void setBrule(boolean estBrule) {
        this.estBrule = estBrule;
    }

    //Méthode ajouté
    public boolean estBrule(){return estBrule;}

    //Méthode ajouté
    public boolean estKO(){
        return cartePokemon.getPointsVie()-degats<=0;
    }

    // Méthode ajouté 
    public boolean aEteJoueCeTour() {
        return joueCeTour;
    }
    // Méthode ajouté
    public void setJoueCeTour(boolean joueCeTour) {
        this.joueCeTour = joueCeTour;
    }
}
