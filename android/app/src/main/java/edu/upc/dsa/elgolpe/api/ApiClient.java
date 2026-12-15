package edu.upc.dsa.elgolpe.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Crea una única instància de Retrofit per a tota l'app.
 *
 * 10.0.2.2 és l'adreça amb què l'emulador d'Android veu el "localhost" de l'ordinador.
 * Si proveu amb un mòbil real, canvieu-la per la IP de l'ordinador a la xarxa
 * (i al Main.java del servidor, BASE_URI ha de ser http://0.0.0.0:8080/dsaApp/).
 */
public class ApiClient {

    // Emulador: el servidor corre en el ordenador de desarrollo.
    private static final String URL_EMULADOR = "http://10.0.2.2:8080/dsaApp/elgolpe/";

    // Produccion: la maquina de la asignatura, por el puerto 80 (proxy). Sin :8080.
    private static final String URL_PRODUCCION = "http://dsa3.upc.edu/dsaApp/elgolpe/";

    // Poner a true para la demo contra el servidor de produccion.
    private static final boolean USAR_PRODUCCION = false;

    public static final String BASE_URL = USAR_PRODUCCION ? URL_PRODUCCION : URL_EMULADOR;

    private static ElGolpeApi api;

    private ApiClient() {
    }

    public static synchronized ElGolpeApi getApi() {
        if (api == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            api = retrofit.create(ElGolpeApi.class);
        }
        return api;
    }
}
