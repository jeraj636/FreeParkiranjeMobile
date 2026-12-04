package si.freeparkiranje.app.logika.api.modeli.rezervacija;

public class RezervacijaRequest {
    private String registrska;
    private String zac;
    private String kon;
    private int parkingID;

    // Čas v obliki "2026-12-04 08:00:00"
    public RezervacijaRequest(String registrska, String zac, String kon, int parkingID) {
        this.registrska = registrska;
        this.zac = zac;
        this.kon = kon;
        this.parkingID = parkingID;
    }
}