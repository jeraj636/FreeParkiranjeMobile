package si.freeparkiranje.app.logika.api.modeli;

public class Response {
    private String info;
    public boolean ok(){
        return info != null && info.equalsIgnoreCase("ok");
    }
    public String getMessage(){
        return this.info;
    }
}
