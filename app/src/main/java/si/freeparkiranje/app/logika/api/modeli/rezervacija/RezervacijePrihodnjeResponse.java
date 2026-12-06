package si.freeparkiranje.app.logika.api.modeli.rezervacija;

import java.util.ArrayList;
import java.util.List;

import si.freeparkiranje.app.logika.api.modeli.Response;

public class RezervacijePrihodnjeResponse extends Response {

    // Ena rezervacija, kot jo vrne strežnik.
    public static class Rezervacija {
        private int id;
        private String zac;         // "2026-12-06 08:00:00"
        private String kon;
        private int parkingID;
        private String registrska;

        public int getId() { return id; }
        public String getZac() { return zac; }
        public String getKon() { return kon; }
        public int getParkingID() { return parkingID; }
        public String getRegistrska() { return registrska; }
    }

    private List<Rezervacija> rezervacije;

    public List<Rezervacija> getRezervacije() {
        return rezervacije != null ? rezervacije : new ArrayList<>();
    }
}