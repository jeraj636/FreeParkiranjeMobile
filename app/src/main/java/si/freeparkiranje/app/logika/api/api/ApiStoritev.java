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

public interface ApiStoritev {
    @POST("prijavaAndroid")
    Call<PrijavaAndroidResponse> prijavaAndroid(@Body PrijavaAndroidRequest zahteva);

    @POST("prijavaToken")
    Call<PrijavaTokenResponse> prijavaToken(@Body PrijavaTokenRequest zahteva);
    @POST("registracija")
    Call<RegistracijaResponse> registracija(@Body RegistracijaRequest zahteva);

    @POST("jaz")
    Call<JazResponse> jaz(@Body JazRequest zahteva);

}
