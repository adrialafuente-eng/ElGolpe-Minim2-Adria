package edu.upc.dsa.elgolpe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.models.PartidaHistorial;

/** Historial de partides al perfil (issue #51): museu, data, resultat, temps i monedes guanyades. */
public class PartidaAdapter extends RecyclerView.Adapter<PartidaAdapter.ViewHolder> {

    private final List<PartidaHistorial> partides = new ArrayList<>();

    public void setPartides(List<PartidaHistorial> noves) {
        partides.clear();
        if (noves != null) partides.addAll(noves);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_partida, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PartidaHistorial p = partides.get(position);
        Context c = h.itemView.getContext();
        h.tvMuseu.setText(p.getMuseo() != null ? p.getMuseo() : c.getString(R.string.historial_museu, p.getMuseoId()));
        h.tvData.setText(p.getFecha());
        h.tvTemps.setText(c.getString(R.string.historial_temps, p.getTiempoSegundos() / 60, p.getTiempoSegundos() % 60));
        if (p.isExito()) {
            h.tvResultat.setText(R.string.historial_exit);
            h.tvResultat.setTextColor(ContextCompat.getColor(c, android.R.color.holo_green_dark));
            h.tvMonedes.setText(c.getString(R.string.historial_monedes, p.getMonedasGanadas()));
        } else {
            h.tvResultat.setText(R.string.historial_fracas);
            h.tvResultat.setTextColor(ContextCompat.getColor(c, android.R.color.holo_red_dark));
            h.tvMonedes.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return partides.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMuseu, tvData, tvResultat, tvTemps, tvMonedes;

        ViewHolder(View v) {
            super(v);
            tvMuseu = v.findViewById(R.id.tvMuseu);
            tvData = v.findViewById(R.id.tvData);
            tvResultat = v.findViewById(R.id.tvResultat);
            tvTemps = v.findViewById(R.id.tvTemps);
            tvMonedes = v.findViewById(R.id.tvMonedes);
        }
    }
}
