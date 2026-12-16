# El Golpe · App Android

App Android (Java) del joc El Golpe. Fa servir l'API REST del servidor d'aquest mateix repo.

## Què hi ha fet

- **Splash screen** (`SplashActivity`): és la primera pantalla en obrir l'app. Mostra el nom del joc durant 1,5 segons. Després va a la pantalla principal si hi ha una sessió guardada a SharedPreferences, o al login si no n'hi ha.
- **Client Retrofit** (`api/ApiClient.java`, `api/ElGolpeApi.java`): una sola instància per a tota l'app, amb Gson i el log de les peticions al Logcat (filtre `okhttp`).
- **Registre** (`RegisterActivity`): crida `POST /usuarios/registro`. Comprova abans d'enviar res que hi hagi tots els camps, que el correu sigui vàlid i que les dues contrasenyes coincideixin. Mostra els errors 400 i 409 del servidor. Si el compte es crea, la sessió queda iniciada.
- **Login** (`LoginActivity`): crida `POST /usuarios/login` i mostra els errors 400 i 401. Guarda l'usuari (id, nom, email i monedes) a SharedPreferences amb `SessionManager`. Si en tornar a obrir l'app ja hi ha una sessió guardada, entra directament.
- **Pantalla principal** (`MainActivity`): mostra el nom i les monedes, i té botons per anar a la botiga, a l'inventari i al perfil, i per tancar la sessió.
- **Perfil** (`PerfilActivity`, issue #44): avatar, nom, correu i monedes de l'usuari. Les dades surten de `SessionManager`. L'avatar es carrega des d'una URL amb **Glide** (si no hi ha connexió, surt una icona d'error).
- **Historial de partides** (al perfil, issue #51): crida `GET /usuarios/{id}/partidas` i mostra cada partida (museu, data, si s'ha aconseguit el robatori, temps i monedes guanyades), la més recent primer. Adaptador: `PartidaAdapter`.
- **Eliminar el compte** (al perfil, issue #52): el botó «Eliminar compte» obre un diàleg que avisa que no es pot desfer i demana la contrasenya. Crida `POST /usuarios/{id}/eliminar`; si va bé, tanca la sessió i torna al login.
- **Només en vertical**: totes les activitats tenen `android:screenOrientation="portrait"` al manifest.

## Com provar-ho

1. Engegueu el servidor (`Main.java`). Ha de respondre a `http://localhost:8080/dsaApp/`.
2. Obriu la carpeta `android/` amb Android Studio (File → Open) i espereu que acabi el Gradle sync.
3. Executeu l'app en un **emulador**. Allà, `10.0.2.2` és el `localhost` de l'ordinador.

Per provar-la amb un **mòbil real**:
- A `ApiClient.BASE_URL`, poseu la IP de l'ordinador (per exemple `http://192.168.1.20:8080/dsaApp/elgolpe/`).
- Al `Main.java` del servidor, poseu `BASE_URI = "http://0.0.0.0:8080/dsaApp/"` perquè accepti connexions de fora.
- El mòbil i l'ordinador han d'estar a la mateixa xarxa.

## Per a la resta de l'equip

- L'id de l'usuari que ha iniciat sessió s'agafa amb `new SessionManager(context).getUsuarioId()`.
- Les rutes noves (botiga, compres, inventari...) s'afegeixen a `ElGolpeApi`. Les rutes van sense `/` inicial, per exemple `@GET("tienda/objetos")`.
- Després d'una compra, actualitzeu les monedes amb `sessio.setMonedas(...)`.
- Per mostrar una imatge des d'una URL: `Glide.with(this).load(url).into(imageView);` (Glide ja és a `app/build.gradle`).
