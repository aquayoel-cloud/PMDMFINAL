package com.example.listapokemon;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView rvPokemon = findViewById(R.id.rvPokemon);
        rvPokemon.setLayoutManager(new LinearLayoutManager(this));

        List<Pokemon> listaPokemon = new ArrayList<>();

        try {
            JSONArray array = new JSONArray(leerRaw(R.raw.datos));
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                int id = objeto.getInt("id");
                String nombre = objeto.getString("nombre");
                String tipo = objeto.getString("tipo");
                String imagen = objeto.getString("imagen");

                listaPokemon.add(new Pokemon(id, nombre, tipo, imagen));
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error al leer datos.json", e);
            Toast.makeText(this, "Error al cargar los Pokémon desde el JSON", Toast.LENGTH_LONG).show();
        }

        PokemonAdapter adaptador = new PokemonAdapter(listaPokemon);
        rvPokemon.setAdapter(adaptador);
    }

    private String leerRaw(int idRecurso) throws IOException {
        try (InputStream entrada = getResources().openRawResource(idRecurso);
             BufferedReader lector = new BufferedReader(
                     new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            StringBuilder texto = new StringBuilder();
            String linea;
            while ((linea = lector.readLine()) != null) {
                texto.append(linea).append('\n');
            }
            return texto.toString();
        }
    }
}