package si.freeparkiranje.app.logika.api.modeli.prijavaAndroid;

import si.freeparkiranje.app.logika.api.modeli.Response;

public class PrijavaAndroidResponse extends Response {
    private String token;
    public String getToken(){
        return this.token;
    }
}
