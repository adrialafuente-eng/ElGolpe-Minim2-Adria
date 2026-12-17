package edu.upc.dsa.elgolpe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.models.Faq;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.ViewHolder> {

    private final List<Faq> faqs = new ArrayList<>();

    public void setFaqs(List<Faq> noves) {
        faqs.clear();
        faqs.addAll(noves);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faq, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Faq faq = faqs.get(position);
        h.tvPregunta.setText(faq.getQuestion());
        h.tvResposta.setText(faq.getAnswer());
        h.tvInfo.setText(faq.getSender() + " · " + faq.getDate());
    }

    @Override
    public int getItemCount() {
        return faqs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPregunta;
        final TextView tvResposta;
        final TextView tvInfo;

        ViewHolder(View v) {
            super(v);
            tvPregunta = v.findViewById(R.id.tvPregunta);
            tvResposta = v.findViewById(R.id.tvResposta);
            tvInfo = v.findViewById(R.id.tvInfo);
        }
    }
}