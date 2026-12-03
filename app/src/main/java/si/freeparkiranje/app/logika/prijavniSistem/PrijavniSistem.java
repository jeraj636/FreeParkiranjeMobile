package si.freeparkiranje.app.logika.prijavniSistem;

import static androidx.compose.runtime.SnapshotStateKt.mutableStateOf;
import static androidx.compose.runtime.SnapshotStateKt.structuralEqualityPolicy;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.compose.runtime.MutableState;

import java.io.IOException;

import retrofit2.Response;
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec;
import si.freeparkiranje.app.logika.api.modeli.prijavaAndroid.PrijavaAndroidRequest;
import si.freeparkiranje.app.logika.api.modeli.prijavaAndroid.PrijavaAndroidResponse;
import si.freeparkiranje.app.logika.api.modeli.prijavaToken.PrijavaTokenRequest;
import si.freeparkiranje.app.logika.api.modeli.prijavaToken.PrijavaTokenResponse;
import si.freeparkiranje.app.logika.api.modeli.registracija.RegistracijaRequest;
import si.freeparkiranje.app.logika.api.modeli.registracija.RegistracijaResponse;
import si.freeparkiranje.app.logika.jaz.Jaz;
import si.freeparkiranje.app.logika.prijavniSistem.token.Token;

public class PrijavniSistem {
    private static final MutableState<Boolean> aliSemPrijavljen =
            mutableStateOf(null,structuralEqualityPolicy());

    public static Boolean aliSemPrijavljen() {
        return aliSemPrijavljen.getValue();
    }

    public static boolean prijavaSToken(Context con) throws NapakaPriPrijavi {
        String token = Token.getToken(con);
        if (!token.isEmpty()) {
            try {
                Response<PrijavaTokenResponse> response = ApiOdjemalec.getApi().prijavaToken(new PrijavaTokenRequest(token)).execute();
                PrijavaTokenResponse rezultat = response.body();
                if (!response.isSuccessful()
                        || rezultat == null
                        || !rezultat.ok()) {
                    Token.pobrisi(con);
                    aliSemPrijavljen.setValue(false);
                    return false;
                }
                aliSemPrijavljen.setValue(true);
                Jaz.init();
                return true;
            } catch (IOException e) {
                Token.pobrisi(con);
                throw new NapakaPriPrijavi("Ni se mogoče prijaviti");
            }
        }
        return false;
    }

    public static boolean prijaviMe(String upIme, String upGeslo, Context con) throws NapakaPriPrijavi {
        try {
            Response<PrijavaAndroidResponse> response = ApiOdjemalec.getApi().prijavaAndroid(new PrijavaAndroidRequest(upIme, upGeslo)).execute();
            PrijavaAndroidResponse rezultat = response.body();
            if (response.isSuccessful() && rezultat != null && rezultat.ok()) {
                Token.setToken(con, rezultat.getToken());
                Log.d("neki", "prijaviMe: "+rezultat.getToken());
                aliSemPrijavljen.setValue(true);
                Jaz.init();
                return true;
            } else {
                throw new NapakaPriPrijavi("Napačno uporabniško ime ali geslo");
            }
        } catch (IOException e) {
            throw new NapakaPriPrijavi("Napačno uporabniško ime ali geslo");
        }
    }

    public static boolean registrirajMe(String upIme, String upGeslo, Context con) throws NapakaPriRegistraciji, NapakaPriPrijavi {
        try {
            Response<RegistracijaResponse> response = ApiOdjemalec.getApi().registracija(new RegistracijaRequest(upIme, upGeslo)).execute();
            RegistracijaResponse rezultat = response.body();
            if (response.isSuccessful() && rezultat != null && rezultat.ok()) {
                return prijaviMe(upIme, upGeslo, con);

            } else {
                throw new NapakaPriRegistraciji("Uporabniško ime je že zasedeno");
            }
        } catch (IOException e) {
            throw new NapakaPriRegistraciji("Uporabniško ime je že zasedeno");
        }
    }

    public static void odjaviMe(Context con) {
        aliSemPrijavljen.setValue(false);
        Token.pobrisi(con);
    }

    public static class NapakaPriRegistraciji extends Exception {
        public NapakaPriRegistraciji(String msg) {
            super(msg);
        }
    }

    public static class NapakaPriPrijavi extends Exception {
        public NapakaPriPrijavi(String msg) {
            super(msg);
        }
    }
}
