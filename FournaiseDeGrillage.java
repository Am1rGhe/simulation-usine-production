import java.util.List;
import java.util.Map;

public class FournaiseDeGrillage extends Machine {
    //   .......
    //   ...f...
    //   ...O...
    //   .eOMOs.
    //   .......
    // M( x,   y )   : Première case occupé par la Founaise
    // O( x-1, y )   : deuxième case occupé par la Fournaise
    // O( x,   y-1 ) : troisième case occupé par la Fournaise
    // O( x+1, y )   : quatrième case occupé par la Fournaise
    // e( x-2, y )   : Case où la Fournaise prend ses entrées pour la boite 1.
    // f( x,   y-2 ) : Case où la Fournaise prend ses entrées pour la boite 2.
    // s( x+2, y )   : Case où la Fournaise place les sorties.

    public FournaiseDeGrillage(int positionX, int positionY) {
        super(positionX, positionY);
        initialiserRecettes();
    }

    private boolean estVidePlaceStation(int x, int y, Usine parent) {
        return parent.stations[y][x] != null;
    }

    private boolean estVidePlaceLogistique(int x, int y, Usine parent) {
        return parent.logistique.getTapis(x, y) != TapisRoulant.VIDE;
    }

    public void placer(int x, int y, Usine parent) throws PlacementIncorrectException {
        if (
                estVidePlaceStation(x, y, parent) || estVidePlaceStation(x-1, y , parent) || estVidePlaceStation(x, y - 1, parent)
                        || estVidePlaceStation(x+1, y, parent) ||
                        estVidePlaceLogistique(x, y, parent) || estVidePlaceLogistique(x - 1, y, parent) ||
                        estVidePlaceLogistique(x, y - 1, parent) || estVidePlaceLogistique(x+1, y , parent) ||
                        estVidePlaceLogistique(x , y - 2, parent) || estVidePlaceLogistique(x + 2, y , parent)
        ) {
            throw new PlacementIncorrectException();
        } else {
            parent.stations[y][x] = this;
            parent.stations[y][x + 1] = this;
            parent.stations[y - 1][x] = this;
            parent.stations[y][x-1] = this;
            parent.logistique.setTapis(x, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x + 1, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x, y - 1, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x-1, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x-2 , y , TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x , y-2 , TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x + 2, y, TapisRoulant.OCCUPE);


        }
    }


    protected void initialiserRecettes() {
        // Recette 1: Acanthite → Litharge

        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.LITHARGE, 1,
                        IdentiteProduit.COKE, 1
                ),
                IdentiteProduit.OXYDE_ARGENT,
                14 // tours
        ));
        // Recette 2: 7 Cuivre + 1 Étain → Bronze
        recettes.add(new Recette(
                Map.of(
                IdentiteProduit.CASSITERITE, 1,
                IdentiteProduit.COKE, 1
        ),
                IdentiteProduit.OXYDE_ETAIN,
                12 // tours

        ));
        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.POUDRE_CASSITERITE, 1,
                        IdentiteProduit.COKE, 1
                ),
                IdentiteProduit.OXYDE_ETAIN,
                12 // tours

        ));
        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.CHALCOCITE, 1,
                        IdentiteProduit.COKE, 1
                ),
                IdentiteProduit.OXYDE_CUIVRE,
                13 // tours

        ));
        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.POUDRE_CHALCOCITE, 1,
                        IdentiteProduit.COKE, 1
                ),
                IdentiteProduit.OXYDE_CUIVRE,
                12 // tours

        ));
    }

    @Override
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
        System.out.println("be");
        for (Fournaise.PositionEntree pos : positionsEntree()) {
            Produit p = parent.logistique.extraireItem(pos.x(), pos.y());
            if (p != null) {
                System.out.println("merge");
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
                new Fournaise.PositionEntree(this.positionX - 1, this.positionY ), // Position boite 1
                new Fournaise.PositionEntree(this.positionX , this.positionY - 2)  // Position boite 2
        );
    }

    record PositionEntree(int x, int y) {
    }

    private int positionSortieX() {
        return positionX + 2;
    }

    private int positionSortieY() {
        return positionY;
    }
}