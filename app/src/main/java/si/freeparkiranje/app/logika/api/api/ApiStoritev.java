package si.freeparkiranje.app.logika.api.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import si.freeparkiranje.app.logika.api.modeli.jaz.JazRequest;
import si.freeparkiranje.app.logika.api.modeli.jaz.JazResponse;
import si.freeparkiranje.app.logika.api.modeli.prijavaAndroid.PrijavaAndroidRequest;
import si.freeparkiranje.app.logika.api.modeli.prijavaAndroid.PrijavaAndroidResponse;
import si.freeparkiranje.app.logika.api.modeli.prijavaToken.PrijavaTokenRequest;
import si.freeparkiranje.app.logika.api.modeli.prijavaToken.PrijavaTokenResponse;
import si.freeparkiranje.app.logika.api.modeli.registracija.RegistracijaRequest;
import si.freeparkiranje.app.logika.api.modeli.registracija.RegistracijaResponse;
import retrofit2.http.Path;
import si.freeparkiranje.app.logika.api.modeli.Response;
import si.freeparkiranje.app.logika.api.modeli.avto.AvtoRequest;
import si.freeparkiranje.app.logika.api.modeli.prostost.ProstostRequest;
import si.freeparkiranje.app.logika.api.modeli.prostost.ProstostResponse;
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijaRequest;
import si.freeparkiranje.app.logika.api.modeli.parkirplaci.ParkirplaciResponse;
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijaIdRequest;
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijePrihodnjeResponse;
public interface ApiStoritev {
    @POST("prijavaAndroid")
    Call<PrijavaAndroidResponse> prijavaAndroid(@Body PrijavaAndroidRequest zahteva);

    @POST("prijavaToken")
    Call<PrijavaTokenResponse> prijavaToken(@Body PrijavaTokenRequest zahteva);

    @POST("registracija")
    Call<RegistracijaResponse> registracija(@Body RegistracijaRequest zahteva);

    @POST("jaz")
    Call<JazResponse> jaz(@Body JazRequest zahteva);

    @POST("avto/{akcija}")
    Call<Response> avto(@Path("akcija") String akcija, @Body AvtoRequest zahteva);

    @POST("prostost")
    Call<ProstostResponse> prostost(@Body ProstostRequest zahteva);

    @POST("rezervacija/{akcija}")
    Call<Response> rezervacija(@Path("akcija") String akcija, @Body RezervacijaRequest zahteva);

    @POST("parkirplaci")
    Call<ParkirplaciResponse> parkirplaci();

    @POST("rezervacija/prihodnje")
    Call<RezervacijePrihodnjeResponse> mojeRezervacije(@Body RezervacijaIdRequest zahteva);
    @POST("rezervacija/prihodnjeAdmin")
    Call<RezervacijePrihodnjeResponse> adminRezervacije(@Body RezervacijaIdRequest zahteva);

    @POST("rezervacija/skenslaj")
    Call<Response> preklicRezervacije(@Body RezervacijaIdRequest zahteva);
    @POST("rezervacija/skenslajAdmin")
    Call<Response> preklicRezervacijeA(@Body RezervacijaIdRequest zahteva);
    @POST("vip")
    Call<Response> postaniVip();
}