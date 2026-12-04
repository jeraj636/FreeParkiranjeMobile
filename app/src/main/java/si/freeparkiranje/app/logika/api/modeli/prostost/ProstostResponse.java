package si.freeparkiranje.app.logika.api.modeli.prostost;

import java.util.ArrayList;
import java.util.List;

import si.freeparkiranje.app.logika.api.modeli.Response;

public class ProstostResponse extends Response {
    private List<Integer> parkirplaci;

    public List<Integer> getParkirplaci() {
        return parkirplaci != null ? parkirplaci : new ArrayList<>();
    }
}