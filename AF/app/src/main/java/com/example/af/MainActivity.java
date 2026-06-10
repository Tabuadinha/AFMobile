package com.example.af;

// Importa classes de permissão e interface
import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

// Activity base do Android
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.*;

// API de localização do Google
import com.google.android.gms.location.*;

// Firebase Firestore (banco de dados)
import com.google.firebase.firestore.*;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    // Textos da tela
    TextView txtLat, txtLon;

    // Spinner de categorias
    Spinner spinner;

    // Lista de resultados
    RecyclerView recycler;

    // Coordenadas do usuário
    double lat, lon;

    // Serviço de localização do Android (GPS)
    FusedLocationProviderClient client;

    // Banco de dados Firebase
    FirebaseFirestore db;

    // Lista de categorias disponíveis
    List<String> categorias = Arrays.asList(
            "farmacia",
            "hospital",
            "escola",
            "restaurante",
            "mercado"
    );

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        // Conecta Java com XML da tela
        setContentView(R.layout.activity_main);

        // Liga componentes do XML ao Java
        txtLat = findViewById(R.id.txtLat);
        txtLon = findViewById(R.id.txtLon);
        spinner = findViewById(R.id.spinner);
        recycler = findViewById(R.id.recycler);

        // Inicializa Firebase
        db = FirebaseFirestore.getInstance();

        // Coloca lista no Spinner
        spinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                categorias));

        // Inicializa serviço de GPS
        client = LocationServices.getFusedLocationProviderClient(this);

        // Pede permissão de localização ao usuário
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                1
        );

        // Pega localização atual
        getLocation();

        // Botão de busca
        findViewById(R.id.btnBuscar).setOnClickListener(v -> buscar());

        // Abre tela de salvos
        findViewById(R.id.btnSalvos).setOnClickListener(v ->
                startActivity(new Intent(this, SalvosActivity.class)));
    }

    // FUNÇÃO: pega GPS do celular
    private void getLocation() {

        client.getLastLocation()
                .addOnSuccessListener(location -> {

                    // Se conseguiu pegar localização
                    if (location != null) {

                        lat = location.getLatitude(); // latitude atual
                        lon = location.getLongitude(); // longitude atual

                        // Mostra na tela
                        txtLat.setText("Lat: " + lat);
                        txtLon.setText("Lon: " + lon);
                    }
                });
    }

    // FUNÇÃO: simula busca de locais próximos
    private void buscar() {

        String cat = spinner.getSelectedItem().toString();

        // Query da Overpass API (estrutura de busca geográfica)
        String query =
                "[out:json];node['amenity'='" + cat + "']" +
                        "(around:3000," + lat + "," + lon + ");out;";

        // Lista de resultados (simulada)
        List<LocalSalvo> lista = new ArrayList<>();

        LocalSalvo l = new LocalSalvo();

        // Nome fictício do local
        l.nome = "Lugar encontrado: " + cat;

        // Categoria escolhida
        l.categoria = cat;

        // Coordenadas atuais
        l.lat = lat;
        l.lon = lon;

        lista.add(l);

        // Configura RecyclerView
        recycler.setLayoutManager(new LinearLayoutManager(this));

        // Seta adapter da lista
        recycler.setAdapter(new LocalAdapter(lista, this, db));
    }
}