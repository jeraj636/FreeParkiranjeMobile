package si.freeparkiranje.app.logika.jaz;

import static androidx.compose.runtime.SnapshotStateKt.mutableStateOf;
import static androidx.compose.runtime.SnapshotStateKt.structuralEqualityPolicy;

import androidx.compose.runtime.MutableState;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec;
import si.freeparkiranje.app.logika.api.modeli.jaz.JazRequest;
import si.freeparkiranje.app.logika.api.modeli.jaz.JazResponse;

public class Jaz {
    private static final MutableState<String> ime = mutableStateOf("", structuralEqualityPolicy());
    private static final MutableState<String> role = mutableStateOf("", structuralEqualityPolicy());

    // Za sezname lahko uporabimo MutableState ali pa preprosto osvežimo stanje,
    // pri čemer je za besedila ključno, da sprožijo rekompozicijo.
    private static List<String> avti = new ArrayList<>();

    public static String getRole() {
        return role.getValue() != null ? role.getValue() : "";
    }

    public static String getIme() {
        return ime.getValue() != null ? ime.getValue() : "";
    }

    public static List<String> getAvti() {
        return avti != null ? avti : new ArrayList<>();
    }

    public static void init() {
        try {
            Response<JazResponse> response = ApiOdjemalec.getApi().jaz(new JazRequest()).execute();
            JazResponse odg = response.body();
            if (response.isSuccessful() && odg != null && odg.ok()) {
                ime.setValue(odg.getIme());
                role.setValue(odg.getRole());
                avti = odg.getAvti();
            } else {
                pocisti();
            }
        } catch (Exception e) {
            pocisti();
        }
    }

    private static void pocisti() {
        ime.setValue("");
        role.setValue("");
        avti = new ArrayList<>();
    }
}