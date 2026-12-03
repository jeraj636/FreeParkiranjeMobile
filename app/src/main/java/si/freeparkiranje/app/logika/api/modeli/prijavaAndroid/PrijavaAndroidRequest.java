package si.freeparkiranje.app.logika.api.modeli.prijavaAndroid;

public class PrijavaAndroidRequest {
    private String upIme;
    private String upGeslo;

    public PrijavaAndroidRequest(String upIme,String upGeslo)
    {
        this.upIme = upIme;
        this.upGeslo = upGeslo;
    }
}
