package edu.upc.dsa.elgolpe;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Faq;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FaqsActivity extends AppCompatActivity {

    private FaqAdapter adapter;
    private TextView tvMissatge;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faqs);
        setTitle(R.string.faqs_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvMissatge = findViewById(R.id.tvMissatge);
        progress = findViewById(R.id.progress);
        RecyclerView recycler = findViewById(R.id.recycler);

        adapter = new FaqAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        carregarFaqs();
    }

    private void carregarFaqs() {
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);

        ApiClient.getApi().getFaqs().enqueue(new Callback<List<Faq>>() {
            @Override
            public void onResponse(@NonNull Call<List<Faq>> call, @NonNull Response<List<Faq>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setFaqs(response.body());
                    if (adapter.getItemCount() == 0) mostrarMissatge(getString(R.string.faqs_buit));
                } else {
                    mostrarMissatge(getString(R.string.error_servidor, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Faq>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatge(getString(R.string.error_connexio));
            }
        });
    }

    private void mostrarMissatge(String text) {
        tvMissatge.setText(text);
        tvMissatge.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}