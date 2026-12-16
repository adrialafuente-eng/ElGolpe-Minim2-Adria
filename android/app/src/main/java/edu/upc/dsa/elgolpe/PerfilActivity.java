package edu.upc.dsa.elgolpe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.EliminarCuentaRequest;
import edu.upc.dsa.elgolpe.models.PartidaHistorial;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

/**
 * Pantalla de perfil (issue #44): avatar, nom, correu i monedes de l'usuari que ha iniciat sessió.
 * Les dades surten de SessionManager (es guarden al fer login), així que no cal cridar l'API.
 * L'avatar es carrega des d'una URL amb Glide. Serveix de base per afegir-hi les insígnies o l'idioma.
 * Sota les dades hi ha l'historial de partides (issue #51), que sí es demana a l'API.
 * Des d'aquí també es pot eliminar el compte (issue #52), confirmant-ho amb la contrasenya.
 */
public class PerfilActivity extends AppCompatActivity {

    // Avatar generat a partir del nom: cada usuari en té un de diferent i sempre el mateix.
    private static final String URL_AVATAR = "https://api.dicebear.com/9.x/pixel-art/png?size=256&seed=";

    private SessionManager sessio;
    private ProgressBar progress;
    private Button btnEliminar;
    private PartidaAdapter adapter;
    private TextView tvHistorialMissatge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);
        setTitle(R.string.perfil_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        sessio = new SessionManager(this);
        progress = findViewById(R.id.progress);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnEliminar.setOnClickListener(v -> demanarConfirmacio());

        RecyclerView rvHistorial = findViewById(R.id.rvHistorial);
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        rvHistorial.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new PartidaAdapter();
        rvHistorial.setAdapter(adapter);
        tvHistorialMissatge = findViewById(R.id.tvHistorialMissatge);
        carregarHistorial();

        TextView tvNom = findViewById(R.id.tvNom);
        TextView tvEmail = findViewById(R.id.tvEmail);
        TextView tvMonedes = findViewById(R.id.tvMonedes);
        ImageView ivAvatar = findViewById(R.id.ivAvatar);

        tvNom.setText(sessio.getNombre());
        tvEmail.setText(sessio.getEmail());
        tvMonedes.setText(getString(R.string.main_monedes, sessio.getMonedas()));

        // Glide descarrega la imatge en segon pla. Mentre carrega mostra el placeholder
        // i, si falla (per exemple, sense connexió), la imatge d'error.
        Glide.with(this)
                .load(URL_AVATAR + Uri.encode(sessio.getNombre()))
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .circleCrop()
                .into(ivAvatar);
    }

    /** Demana les partides de l'usuari a l'API i les mostra a la llista. */
    private void carregarHistorial() {
        progress.setVisibility(View.VISIBLE);
        tvHistorialMissatge.setVisibility(View.GONE);
        ApiClient.getApi().getHistorial(sessio.getUsuarioId()).enqueue(new Callback<List<PartidaHistorial>>() {
            @Override
            public void onResponse(@NonNull Call<List<PartidaHistorial>> call, @NonNull Response<List<PartidaHistorial>> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    adapter.setPartides(response.body());
                    if (response.body().isEmpty()) mostrarMissatgeHistorial(getString(R.string.historial_buit));
                } else {
                    mostrarMissatgeHistorial(getString(R.string.error_servidor, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PartidaHistorial>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatgeHistorial(getString(R.string.error_connexio));
            }
        });
    }

    private void mostrarMissatgeHistorial(String missatge) {
        tvHistorialMissatge.setText(missatge);
        tvHistorialMissatge.setVisibility(View.VISIBLE);
    }

    /** Diàleg que avisa que no es pot desfer i demana la contrasenya. */
    private void demanarConfirmacio() {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(getString(R.string.camp_contrasenya));
        layout.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText etContrasenya = new TextInputEditText(layout.getContext());
        etContrasenya.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etContrasenya);

        // marge als costats perquè el camp no toqui les vores del diàleg
        FrameLayout contenidor = new FrameLayout(this);
        int marge = (int) (20 * getResources().getDisplayMetrics().density);
        contenidor.setPadding(marge, 0, marge, 0);
        contenidor.addView(layout);

        AlertDialog dialeg = new AlertDialog.Builder(this)
                .setTitle(R.string.perfil_eliminar_titol)
                .setMessage(R.string.perfil_eliminar_text)
                .setView(contenidor)
                .setNegativeButton(R.string.perfil_eliminar_cancelar, null)
                .setPositiveButton(R.string.perfil_eliminar_confirmar, null)
                .create();
        dialeg.show();
        // el botó es configura després de show() perquè el diàleg no es tanqui si el camp és buit
        dialeg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String contrasenya = etContrasenya.getText() == null ? "" : etContrasenya.getText().toString();
            if (contrasenya.isEmpty()) {
                layout.setError(getString(R.string.error_camp_buit));
                return;
            }
            dialeg.dismiss();
            eliminarCompte(contrasenya);
        });
    }

    private void eliminarCompte(String contrasenya) {
        progress.setVisibility(View.VISIBLE);
        btnEliminar.setEnabled(false);
        ApiClient.getApi().eliminarCuenta(sessio.getUsuarioId(), new EliminarCuentaRequest(contrasenya))
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                        progress.setVisibility(View.GONE);
                        btnEliminar.setEnabled(true);
                        if (response.code() == 204 || response.code() == 404) {
                            // 404: el compte ja no existeix, així que també es tanca la sessió
                            avisar(getString(R.string.perfil_eliminar_fet));
                            sessio.cerrarSesion();
                            tornarAlLogin();
                        } else if (response.code() == 401) {
                            avisar(getString(R.string.error_401_contrasenya));
                        } else {
                            avisar(getString(R.string.error_servidor, response.code()));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        btnEliminar.setEnabled(true);
                        avisar(getString(R.string.error_connexio));
                    }
                });
    }

    private void avisar(String missatge) {
        Toast.makeText(this, missatge, Toast.LENGTH_LONG).show();
    }

    /** Torna al login i esborra l'historial de pantalles, perquè no es pugui tornar enrere. */
    private void tornarAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
