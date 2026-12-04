package si.freeparkiranje.app.logika.api.modeli.parkirplaci;

// Eno parkirno mesto, kot ga vrne strežnik.
public class Mesto {
    private int id;
    private int x;
    private int y;
    private int smer;       // 1 = navpično (1 x 2), 0 = vodoravno (2 x 1)
    private int placljivo;  // 1 = plačljivo (samo VIP), 0 = brezplačno

    public int getId() { return id; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getSmer() { return smer; }
    public boolean jePlacljivo() { return placljivo == 1; }

    public int getSirina() { return smer == 0 ? 2 : 1; }
    public int getVisina() { return smer == 0 ? 1 : 2; }
}