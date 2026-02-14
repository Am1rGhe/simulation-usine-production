import java.util.*;
/**
 * Fournaise spécialisée pour la production de lingots métalliques
 */
public class Fournaise extends Machine {
    public Fournaise(int x, int y) {
        super(x, y);
        initialiserRecettes();
    }
    private boolean estVidePlaceStation(int x, int y,Usine parent){
    return   parent.stations[y][x] != null;
    }
    private boolean estVidePlaceLogistique(int x, int y,Usine parent) {
        return parent.logistique.getTapis(x, y) != TapisRoulant.VIDE;
    }
    public void placer( int x, int y, Usine parent ) throws PlacementIncorrectException {
        if (
                estVidePlaceStation(x,y,parent) || estVidePlaceStation(x,y+1,parent) || estVidePlaceStation(x,y-1,parent)
                || estVidePlaceStation(x+1,y,parent) ||
                estVidePlaceLogistique(x,y,parent) ||estVidePlaceLogistique(x+1,y,parent) ||
                estVidePlaceLogistique(x,y-1,parent) || estVidePlaceLogistique(x,y+1,parent) )
        {
            throw new PlacementIncorrectException();
        } else {
            parent.stations[y][x] = this;
            parent.stations[y][x+1] = this;
            parent.stations[y-1][x] = this;
            parent.stations[y+1][x] = this;
            parent.logistique.setTapis(x, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x+1, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x, y-1, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x, y+1, TapisRoulant.OCCUPE);




        }
    }


    protected void initialiserRecettes() {
        // Recette 1: Acanthite → Litharge
        recettes.add(new Recette(
                Map.of(IdentiteProduit.ACANTHITE, 1),
                IdentiteProduit.LITHARGE,
                4 // tours
        ));
        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.POUDRE_ACANTHITE, 1

                ),
                IdentiteProduit.LITHARGE,
                4 // tours
        ));
        // Recette 2: 7 Cuivre + 1 Étain → Bronze
        recettes.add(new Recette(
                Map.of(
                        IdentiteProduit.LINGOT_CUIVRE, 7,
                        IdentiteProduit.LINGOT_ETAIN, 1
                ),
                IdentiteProduit.LINGOT_BRONZE,
                4 // tours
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
                parent.logistique.placerItem(positionSortieX(),positionSortieY(), tamponSortie);
                System.out.println(tamponSortie.identite+" final");
                tamponSortie = null;

            }
        } else {
            demarrerProductionSiPossible();

        }




    }

    private void collecterIngredients(Usine parent) {

        for (PositionEntree pos : positionsEntree()) {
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

    private List<PositionEntree> positionsEntree() {
        return List.of(
                new PositionEntree(this.positionX-1, this.positionY-1), // Position boite 1
                new PositionEntree(this.positionX-1, this.positionY+1)  // Position boite 2
        );
    }
    record PositionEntree(int x, int y) {}
    private int positionSortieX() { return positionX + 2; }
    private int positionSortieY() { return positionY; }





}