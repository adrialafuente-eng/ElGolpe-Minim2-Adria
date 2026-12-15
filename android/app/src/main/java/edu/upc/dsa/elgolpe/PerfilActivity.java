package edu.upc.dsa.elgolpe;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

/**
 * Pantalla de perfil (issue #44): avatar, nom, correu i monedes de l'usuari que ha iniciat sessió.
 * Les dades surten de SessionManager (es guarden al fer login), així que no cal cridar l'API.
 * L'avatar es carrega des d'una URL amb Glide. Serveix de base per afegir-hi les insígnies o l'idioma.
 */
public class PerfilActivity extends AppCompatActivity {

    // Avatar generat a partir del nom: cada usuari en té un de diferent i sempre el mateix.
    private static final String URL_AVATAR = "https://api.dicebear.com/9.x/pixel-art/png?size=256&seed=";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);
        setTitle(R.string.perfil_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        SessionManager sessio = new SessionManager(this);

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

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
