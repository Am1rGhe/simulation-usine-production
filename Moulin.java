import java.util.*;

public class Moulin extends Machine {
    //   ......
    //   .eMOs.
    //   ......
    // M( x,   y ) : Première case occupé par le Moulin
    // O( x+1, y ) : deuxième case occupé par le Moulin
    // e( x-1, y ) : Case où le Moulin prend ses entrées.
    // s( x+2, y ) : Case où le Moulin place les sorties.
    private Produit boite1 = null;

    /**
     * Construit un Moulin
     *
     * @param positionX Position en X de la première case du Moulin (M).
     * @param positionY Position en Y de la première case du Moulin (M).
     */
    public Moulin(int positionX, int positionY) {
        super(positionX, positionY);
    }


    @Override
    public void placer(int x, int y, Usine parent) throws PlacementIncorrectException {
        if (parent.stations[y][x] != null || parent.stations[y][x + 1] != null ||
                parent.logistique.getTapis(x, y) != TapisRoulant.VIDE ||
                parent.logistique.getTapis(x + 1, y) != TapisRoulant.VIDE

        ) {
            throw new PlacementIncorrectException();
        } else {
            // Meme remarque que Mine.java
            parent.stations[y][x] = this;

            parent.stations[y][x + 1] = this;

            parent.logistique.setTapis(x, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x + 1, y, TapisRoulant.OCCUPE);

        }
    }

    protected void initialiserRecettes() {

        recettes.add(new Recette(
                Map.of(IdentiteProduit.ACANTHITE, 1), IdentiteProduit.POUDRE_ACANTHITE, 3));

        recettes.add(new Recette(
                Map.of(IdentiteProduit.CASSITERITE, 1), IdentiteProduit.POUDRE_CASSITERITE, 7));
        recettes.add(new Recette(
                Map.of(IdentiteProduit.CHALCOCITE, 1), IdentiteProduit.POUDRE_CHALCOCITE, 3));
    }

    public void tic(Usine parent) {
        // PHASE 1: Collecte des ressources

        collecterIngredients(parent);


        // PHASE 2: Production
        if (tempsRestant > 0) {
            System.out.println(tempsRestant);
            tempsRestant--;
            System.out.println(tamponSortie.identite);
            if (tempsRestant == 0) {
                parent.logistique.placerItem(positionSortieX(), positionSortieY(), tamponSortie);
                System.out.println(tamponSortie.identite + " final");
                tamponSortie = null;

            }
        } else {
            demarrerProductionSiPossible();

        }


    }

    private void collecterIngredients(Usine parent) {

        for (Fournaise.PositionEntree pos : positionsEntree()) {
            Produit p = parent.logistique.extraireItem(pos.x(), pos.y());
            if (p != null) {

                ingredientsActuels.merge(p.identite, 1, Integer::sum);
            }
        }
    }


    private void demarrerProductionSiPossible() {

        for (Recette recette : recettes) {
            if (peutProduire(recette)) {
                consommerIngredients(recette);
                tamponSortie = new Produit(recette.produitSortie);
                tempsRestant = recette.tempsTraitement;
                break;
            }
        }
    }

    private boolean peutProduire(Recette r) {
        for (Map.Entry<IdentiteProduit, Integer> entry : r.ingredients.entrySet()) {
            int quantiteDisponible = ingredientsActuels.getOrDefault(entry.getKey(), 0);
            if (quantiteDisponible < entry.getValue()) {

                return false;
            }
        }
        return true;
    }

    private void consommerIngredients(Recette r) {
        r.ingredients.forEach((produit, quantite) -> {
            int reste = ingredientsActuels.get(produit) - quantite;
            if (reste > 0) {
                ingredientsActuels.put(produit, reste);
            } else {
                ingredientsActuels.remove(produit);


            }
        });
    }

    private List<Fournaise.PositionEntree> positionsEntree() {
        return List.of(
                new Fournaise.PositionEntree(this.positionX - 1, this.positionY - 1) // Position boite 1

        );
    }



    private int positionSortieX() {
        return positionX + 1;
    }

    private int positionSortieY() {
        return positionY;
    }


}