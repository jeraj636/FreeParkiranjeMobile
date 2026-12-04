package si.freeparkiranje.app.logika.api.modeli.parkirplaci;

import java.util.ArrayList;
import java.util.List;

import si.freeparkiranje.app.logika.api.modeli.Response;

public class ParkirplaciResponse extends Response {
    private List<Mesto> parkirplaci;

    public List<Mesto> getParkirplaci() {
        return parkirplaci != null ? parkirplaci : new ArrayList<>();
    }
}