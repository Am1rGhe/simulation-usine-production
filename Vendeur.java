
public class Vendeur extends Station {
    //   ....
    //   .eM.
    //   ....
    // M( x,   y ) : Case occupé par le Vendeur
    // e( x-1, y ) : Case où le Vendeur prends ses entrées.

    public Vendeur( int positionX, int positionY ) {
        super( positionX, positionY );
    }

    @Override
    public void tic( Usine parent ) {

    }

    @Override
    public void placer( int x, int y, Usine parent ) throws PlacementIncorrectException {
        if (parent.stations[y][x] != null ||
                parent.logistique.getTapis(x, y) != TapisRoulant.VIDE ||
                parent.logistique.getTapis(x-1, y) != TapisRoulant.VIDE
        )
        {
            throw new PlacementIncorrectException();
        } else {
            parent.stations[y][x] = this;
            parent.logistique.setTapis(x, y, TapisRoulant.OCCUPE);
            parent.logistique.setTapis(x-1, y, TapisRoulant.OCCUPE);
        }
    }



}

