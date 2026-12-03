package si.freeparkiranje.app.logika.api.modeli.jaz;

import java.util.List;

import si.freeparkiranje.app.logika.api.modeli.Response;

public class JazResponse extends Response {
    private String role;

    private String ime;

    private List<String> avti;

    public String getRole() {
        return role;
    }

    public String getIme() {
        return ime;
    }

    public List<String> getAvti() {
        return avti;
    }
}
