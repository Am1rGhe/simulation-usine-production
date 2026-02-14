import java.util.List;
import java.util.Map;

public class Touraille extends Machine {
    //   ......
    //   .eMO..
    //   ..OOs.
    //   ......
    // M( x,   y )   : Première case occupé par la Touraille
    // O( x+1, y )   : deuxième case occupé par la Touraille
    // O( x,   y+1 ) : troisième case occupé par la Touraille
    // O( x+1, y+1 ) : quatrième case occupé par la Touraille
    // e( x-1, y )   : Case où la Touraille prend ses entrées.
    // s( x+2, y+1 ) : Case où la Touraille place les sorties.

    public Touraille(int positionX, int positionY) {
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
                estVidePlaceStation(x, y, parent) || estVidePlaceStation(x + 1, y, parent) || estVidePlaceStation(x, y + 1, parent)
                        || estVidePlaceStation(x + 1, y + 1, parent) ||
                        estVidePlaceLogistique(x, y, parent) || estVidePlaceLogistique(x + 1, y, parent) ||
                        estVidePlaceLogistique(x, y + 1, parent) || estVidePlaceLogistique(x + 1, y + 1, parent)
        ) {
            throw new PlacementIncorrectException();
        } else {
            parent.stations[y][x] = this;
            parent.stations[y][x + 1] = this;
            parent.stations[y + 1][x] = this;
            parent.stations[y + 1][x + 1] = this;
            parent.logistique.setTapis(x, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x + 1, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x , y + 1, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x + 1, y + 1, TapisRoulant.OCCUPE);




        }
    }


    protected void initialiserRecettes() {
        recettes.add(new Recette(
                Map.of(IdentiteProduit.CHARBON, 1), IdentiteProduit.COKE, 20));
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
                new Fournaise.PositionEntree(this.positionX - 1, this.positionY ) // Position boite 1

        );
    }



    private int positionSortieX() {
        return positionX + 2;
    }

    private int positionSortieY() {
        return positionY+1;
    }
}