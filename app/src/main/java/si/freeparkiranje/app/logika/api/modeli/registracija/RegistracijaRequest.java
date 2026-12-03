package si.freeparkiranje.app.logika.api.modeli.registracija;

public class RegistracijaRequest {
    private String upIme;
    private String upGeslo;

    public RegistracijaRequest(String upIme,String upGeslo)
    {
        this.upIme = upIme;
        this.upGeslo = upGeslo;
    }
}
