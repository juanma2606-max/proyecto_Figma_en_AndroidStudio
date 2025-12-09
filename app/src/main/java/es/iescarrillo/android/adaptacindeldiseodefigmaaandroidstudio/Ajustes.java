package es.iescarrillo.android.adaptacindeldiseodefigmaaandroidstudio;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import es.iescarrillo.android.adaptacindeldiseodefigmaaandroidstudio.R;

public class Ajustes extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ajustes);

        // Cargar fragment inicial: la info del usuario
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new Ajustes_Fragment())
                    .commit();
        }
    }
}