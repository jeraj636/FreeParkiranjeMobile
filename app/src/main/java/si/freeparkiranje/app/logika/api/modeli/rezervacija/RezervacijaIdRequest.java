package si.freeparkiranje.app.logika.api.modeli.rezervacija;

// Za preklic rezervacije in za pregled (kjer id ni potreben).
public class RezervacijaIdRequest {
    private Integer rezervacijaId;

    public RezervacijaIdRequest() {
        this.rezervacijaId = null;
    }

    public RezervacijaIdRequest(int rezervacijaId) {
        this.rezervacijaId = rezervacijaId;
    }
}