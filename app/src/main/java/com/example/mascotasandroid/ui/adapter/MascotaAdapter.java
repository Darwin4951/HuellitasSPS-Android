package com.example.mascotasandroid.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mascotasandroid.R;
import com.example.mascotasandroid.databinding.ItemMascotaBinding;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.util.Edad;

import java.util.ArrayList;
import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.ViewHolder> {

    public interface OnMascotaClick {
        void onMascotaClick(MascotaResponse mascota);
    }

    private final List<MascotaResponse> mascotas = new ArrayList<>();
    private final OnMascotaClick listener;

    public MascotaAdapter(OnMascotaClick listener) {
        this.listener = listener;
    }

    public void reemplazar(List<MascotaResponse> datos) {
        mascotas.clear();
        if (datos != null) {
            mascotas.addAll(datos);
        }
        notifyDataSetChanged();
    }

    public void agregar(List<MascotaResponse> datos) {
        if (datos == null) {
            return;
        }
        int inicio = mascotas.size();
        mascotas.addAll(datos);
        notifyItemRangeInserted(inicio, datos.size());
    }

    public void limpiar() {
        mascotas.clear();
        notifyDataSetChanged();
    }

    public int getCantidad() {
        return mascotas.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMascotaBinding binding = ItemMascotaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MascotaResponse mascota = mascotas.get(position);
        holder.binding.textNombre.setText(mascota.getNombre());
        holder.binding.textEdad.setText(Edad.formatear(holder.binding.getRoot().getContext(), mascota.getEdadMeses()));
        holder.binding.textEstado.setText(mascota.getEstado() == null ? "" : mascota.getEstado());

        Glide.with(holder.binding.imageFoto)
                .load(mascota.getFotoUrl())
                .placeholder(R.drawable.ic_pet_placeholder)
                .error(R.drawable.ic_pet_placeholder)
                .into(holder.binding.imageFoto);

        holder.itemView.setOnClickListener(v -> listener.onMascotaClick(mascota));
    }

    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemMascotaBinding binding;

        ViewHolder(ItemMascotaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
