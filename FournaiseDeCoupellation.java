import java.util.List;
import java.util.Map;

public class FournaiseDeCoupellation extends Machine {
    //   .....
    //   .eO..
    //   ..Ms.
    //   .....
    // M( x,   y )   : Première case occupé par la Founaise
    // O( x,   y-1 ) : deuxième case occupé par la Fournaise
    // e( x-1, y-1 ) : Case où la Fournaise prend ses entrées.
    // s( x+1, y )   : Case où la Fournaise place les sorties.

    public FournaiseDeCoupellation( int positionX, int positionY ) {
        super( positionX, positionY );  initialiserRecettes();
    }
    public void placer( int x, int y, Usine parent ) throws PlacementIncorrectException {
        if ( parent.stations[y][x] != null ||
                parent.stations[y-1][x] != null ||
                parent.logistique.getTapis(x, y) != TapisRoulant.VIDE ||
                parent.logistique.getTapis(x, y-1) != TapisRoulant.VIDE ) {
            throw new PlacementIncorrectException();
        } else {
            parent.stations[y][x] = this;
            parent.stations[y-1][x] = this;




        }
    }


    protected void initialiserRecettes() {
        // Recette 1: Acanthite → Litharge
        recettes.add(new Recette(
                Map.of(IdentiteProduit.OXYDE_ARGENT, 1), IdentiteProduit.LINGOT_ARGENT, 10));

        recettes.add(new Recette(
                Map.of(IdentiteProduit.OXYDE_ETAIN, 1), IdentiteProduit.LINGOT_ETAIN, 2));
        recettes.add(new Recette(
                Map.of(IdentiteProduit.OXYDE_CUIVRE, 1), IdentiteProduit.LINGOT_CUIVRE, 3));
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
                new Fournaise.PositionEntree(this.positionX-1, this.positionY-1)// Position boite 1

        );
    }

    private int positionSortieX() { return positionX + 1; }
    private int positionSortieY() { return positionY; }





}