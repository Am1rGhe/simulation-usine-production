
public class Mine extends Station {
    protected IdentiteProduit minerai;



    public Mine(IdentiteProduit minerai, int positionX, int positionY) {
        super(positionX, positionY);

        this.minerai = minerai;
    }

    @Override
    public void tic(Usine parent) {
        int j=0;
        nbTours++;
        Produit produit=new Produit(this.minerai);

        j = switch (this.minerai) {
            case IdentiteProduit.ACANTHITE -> 2;
            case IdentiteProduit.CASSITERITE -> 7;
            case IdentiteProduit.CHALCOCITE -> 3;
            case IdentiteProduit.CHARBON -> 1;
            default -> j;
        };

    if(this.nbTours==j){parent.logistique.placerItem(positionX+1,positionY,produit);}

    }



    @Override
    public void placer(int x, int y, Usine parent) throws PlacementIncorrectException {
        if (parent.stations[y][x] != null ||
                parent.logistique.getTapis(x, y) != TapisRoulant.VIDE||
                parent.logistique.getTapis(x+1, y) != TapisRoulant.VIDE) {
            throw new PlacementIncorrectException();
        }
        else{ parent.stations[y][x]=this;
            // Ici on est oblige de marquer la place x y occupee car
            // les stations ne marque pas les positions du tapisRoulant
            parent.logistique.setTapis(x, y,TapisRoulant.OCCUPE);
            //Marque la case occupee par le tapis roulant
            parent.logistique.setTapis(x+1, y,TapisRoulant.OCCUPE);
        }
    }
}
