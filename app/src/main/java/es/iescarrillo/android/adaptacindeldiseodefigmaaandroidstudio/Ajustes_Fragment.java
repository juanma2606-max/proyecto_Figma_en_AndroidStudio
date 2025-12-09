package es.iescarrillo.android.adaptacindeldiseodefigmaaandroidstudio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Ajustes_Fragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.ajustes_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        // TODO: Reemplaza esta lista con tus propias imágenes
        ArrayList<Integer> imageList = new ArrayList<>();
        imageList.add(R.drawable.paisaje1);
        imageList.add(R.drawable.paisaje2);
        imageList.add(R.drawable.paisaje3);


        ImageAdapter adapter = new ImageAdapter(getContext(), imageList);
        recyclerView.setAdapter(adapter);
    }
}
