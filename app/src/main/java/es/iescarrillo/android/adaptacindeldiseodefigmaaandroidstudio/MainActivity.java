package es.iescarrillo.android.adaptacindeldiseodefigmaaandroidstudio;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.Task;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap myMap;
    private final int FINE_PERMISSION_CODE = 1;
    Location currentLocation;
    FusedLocationProviderClient fusedLocationProviderClient;
    private SearchView mapSearchView;

    Button btnAjuestes;

    // Executor for background tasks and Handler for UI updates
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        getLastLocation();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        mapSearchView = findViewById(R.id.mapSearch);
        mapSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                // This can be used for search suggestions, but for now it's empty.
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                mapSearchView.clearFocus(); // Hide keyboard
                String location = query.trim();

                if (currentLocation == null) {
                    Toast.makeText(MainActivity.this, "No se puede obtener la ubicación actual", Toast.LENGTH_SHORT).show();
                    return false;
                }

                if (!location.isEmpty()) {
                    // Run geocoding and route drawing in the background
                    executor.execute(() -> {
                        List<Address> addressList = null;
                        try {
                            // Use MainActivity.this for the context
                            Geocoder geocoder = new Geocoder(MainActivity.this);
                            addressList = geocoder.getFromLocationName(location, 1);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }

                        if (addressList != null && !addressList.isEmpty()) {
                            Address address = addressList.get(0);
                            LatLng destination = new LatLng(address.getLatitude(), address.getLongitude());

                            // Now, get the route and draw it
                            drawRoute(currentLocation, destination, address.getFeatureName());
                        } else {
                            handler.post(() -> Toast.makeText(MainActivity.this, "Ubicación no encontrada", Toast.LENGTH_SHORT).show());
                        }
                    });
                }
                return true; // Indicate that the query has been handled
            }
        });

        btnAjuestes = findViewById(R.id.btnAjustes);
        btnAjuestes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Ajustes.class);
            startActivity(intent);
        });
    }

    private void drawRoute(Location originLocation, LatLng destination, String destinationTitle) {
        String url = "https://maps.googleapis.com/maps/api/directions/json?"
                + "origin=" + originLocation.getLatitude() + "," + originLocation.getLongitude()
                + "&destination=" + destination.latitude + "," + destination.longitude
                + "&key=" + "TU_API_KEY_AQUI"; // ⚠️ Reemplaza con tu clave real

        // This continues on the background thread from onQueryTextSubmit's executor
        try {
            String jsonData = downloadUrl(url);
            JsonParser parser = new JsonParser();
            List<List<HashMap<String, String>>> routes = parser.parse(jsonData);

            // Post UI updates to the main thread
            handler.post(() -> {
                if (routes == null || routes.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No se pudo trazar la ruta", Toast.LENGTH_SHORT).show();
                    return;
                }

                myMap.clear(); // Clear previous markers and routes

                // Add marker for the current location
                LatLng originLatLng = new LatLng(originLocation.getLatitude(), originLocation.getLongitude());
                myMap.addMarker(new MarkerOptions().position(originLatLng).title("Mi ubicación"));

                // Add marker for the destination
                myMap.addMarker(new MarkerOptions()
                        .position(destination)
                        .title(destinationTitle)
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

                PolylineOptions lineOptions = null;
                for (List<HashMap<String, String>> path : routes) {
                    ArrayList<LatLng> points = new ArrayList<>();
                    lineOptions = new PolylineOptions();

                    for (HashMap<String, String> point : path) {
                        double lat = Double.parseDouble(point.get("lat"));
                        double lng = Double.parseDouble(point.get("lng"));
                        LatLng position = new LatLng(lat, lng);
                        points.add(position);
                    }

                    lineOptions.addAll(points);
                    lineOptions.width(10);
                    lineOptions.color(Color.BLUE);
                    lineOptions.geodesic(true);
                }

                if (lineOptions != null) {
                    myMap.addPolyline(lineOptions);
                    myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(destination, 14));
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            handler.post(() -> Toast.makeText(MainActivity.this, "Error de red al obtener la ruta", Toast.LENGTH_SHORT).show());
        }
    }


    private String downloadUrl(String strUrl) throws IOException {
        String data = "";
        InputStream iStream = null;
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(strUrl);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.connect();
            iStream = urlConnection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(iStream));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            data = sb.toString();
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (iStream != null) iStream.close();
            if (urlConnection != null) urlConnection.disconnect();
        }
        return data;
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
            return;
        }
        Task<Location> task = fusedLocationProviderClient.getLastLocation();
        task.addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                // If the map is already ready, update it. Otherwise, onMapReady will handle it.
                if (myMap != null) {
                    updateMapWithLocation();
                }
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        myMap.getUiSettings().setZoomControlsEnabled(true);
        updateMapWithLocation();
    }

    private void updateMapWithLocation() {
        // Null check for currentLocation
        if (currentLocation != null && myMap != null) {
            LatLng myLocation = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
            myMap.clear(); // Clear previous markers
            myMap.addMarker(new MarkerOptions().position(myLocation).title("Mi ubicación"));
            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 14));
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        // Corrected signature (removed deviceId)
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(this, "El permiso de localización está denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }


}
