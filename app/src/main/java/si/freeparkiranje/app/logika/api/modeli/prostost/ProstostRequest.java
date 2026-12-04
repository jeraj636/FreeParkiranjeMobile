package si.freeparkiranje.app.logika.api.modeli.prostost;

public class ProstostRequest {
    private String zac;
    private String kon;

    // Čas v obliki "2026-12-04 08:00:00"
    public ProstostRequest(String zac, String kon) {
        this.zac = zac;
        this.kon = kon;
    }
}