package es.iescarrillo.android.adaptacindeldiseodefigmaaandroidstudio;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

// Adaptador para un RecyclerView que muestra imágenes
public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {

    Context context;
    ArrayList<Integer> arrayList;        // Lista de recursos de imágenes (IDs de drawables)
    OnItemClickListener onItemClickListener; // Listener para gestionar clics en cada imagen

    // Constructor del adaptador: recibe el contexto y la lista de imágenes
    public ImageAdapter(Context context, ArrayList<Integer> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Infla el layout que representa cada elemento del RecyclerView
        View view = LayoutInflater.from(context).inflate(R.layout.list_item, parent, false);

        // Devuelve un nuevo ViewHolder conteniendo la vista inflada
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Carga la imagen correspondiente a la posición usando Glide
        Glide.with(context)
                .load(arrayList.get(position)) // Obtiene el recurso de imagen
                .into(holder.imageView);       // Lo coloca en la ImageView del ViewHolder

        // Listener para clics en el elemento del RecyclerView
        holder.itemView.setOnClickListener(view -> {
            if (onItemClickListener != null) {
                // Llama al callback definido desde fuera del adaptador
                onItemClickListener.onClick(holder.imageView, arrayList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        // Devuelve la cantidad de elementos en la lista (necesario para el RecyclerView)
        return arrayList.size();
    }

    // ViewHolder: contiene la referencia a los elementos visuales del layout de cada item
    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView; // ImageView que mostrará cada imagen

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asocia la ImageView del layout al objeto del ViewHolder
            imageView = itemView.findViewById(R.id.list_item_image);
        }
    }

    // Metodo para asignar el listener desde la actividad o fragment
    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    // Interfaz que define qué ocurre cuando se hace clic en un item
    public interface OnItemClickListener {
        void onClick(ImageView imageView, Integer path);
    }
}
