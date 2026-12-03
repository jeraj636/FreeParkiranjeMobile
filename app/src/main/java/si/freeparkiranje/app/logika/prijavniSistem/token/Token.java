package si.freeparkiranje.app.logika.prijavniSistem.token;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class Token {

    private static final String DATOTEKA = "freeparkiranje_varno";
    private static final String KEY = "auth_token";

    private static SharedPreferences odpri(Context con) throws Exception {
        MasterKey kljuc = new MasterKey.Builder(con.getApplicationContext())
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                con.getApplicationContext(),
                DATOTEKA,
                kljuc,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static String getToken(Context con) {
        try {
            return odpri(con).getString(KEY, "");
        } catch (Exception e) {
            return "";
        }
    }

    public static void setToken(Context con, String token) {
        try {
            odpri(con).edit()
                    .putString(KEY, token)
                    .apply();
        } catch (Exception e) {
            // Žetona ne shranimo, če šifriranje ni mogoče.
        }
    }

    public static void pobrisi(Context con) {
        try {
            odpri(con).edit()
                    .remove(KEY)
                    .apply();
        } catch (Exception e) {
            con.deleteSharedPreferences(DATOTEKA);
        }
    }
}