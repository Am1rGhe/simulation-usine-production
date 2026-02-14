
import java.util.*;

public abstract class Machine extends Station {

    public Machine(int x, int y) {
        super(x, y);
    }
    /**
     * Représente une recette de production avec:
     * - ingrédients requis
     * - produit en sortie
     * - temps de traitement
     */
    protected static class Recette {
        final Map<IdentiteProduit, Integer> ingredients;
        final IdentiteProduit produitSortie;
        final int tempsTraitement;

        Recette(Map<IdentiteProduit, Integer> ingredients,
                IdentiteProduit produitSortie,
                int temps) {
            this.ingredients = Collections.unmodifiableMap(ingredients);
            this.produitSortie = produitSortie;
            this.tempsTraitement = temps;
        }
    }

    protected List<Recette> recettes = new ArrayList<>();
    protected Map<IdentiteProduit, Integer> ingredientsActuels = new HashMap<>();
    protected int tempsRestant = 0;
    protected Produit tamponSortie;

    protected abstract void initialiserRecettes();

    /**
     * Méthode abstraite pour initialiser les recettes spécifiques à chaque machine
     */






    @Override
    public void placer(int x, int y, Usine parent) throws PlacementIncorrectException {


    }
}
