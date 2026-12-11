package com.example.tema9;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";
    private RequestQueue cola;
    private List<Pokemon> listaPokemon;
    private PokemonAdapter adaptador;
    private CircularProgressIndicator progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView rvPokemon = findViewById(R.id.rvPokemon);
        rvPokemon.setLayoutManager(new LinearLayoutManager(this));

        progressBar = findViewById(R.id.progressBar);

        listaPokemon = new ArrayList<>();
        adaptador = new PokemonAdapter(listaPokemon);
        rvPokemon.setAdapter(adaptador);

        cola = Volley.newRequestQueue(this);

        cargarDesdeApi();
    }

    private void cargarDesdeApi() {
        progressBar.setVisibility(View.VISIBLE);
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> {
                    progressBar.setVisibility(View.GONE);
                    rellenarLista(respuesta);
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("API", "Error al pedir la lista de la API: " + error.toString());
                    Toast.makeText(this, "No se ha podido conectar con el servidor", Toast.LENGTH_SHORT).show();
                    cargarDesdeLocal();
                });
        cola.add(peticion);
    }

    private void rellenarLista(JSONArray array) {
        listaPokemon.clear();
        Log.d("API", "Recibidos: " + array.length());
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                int id = objeto.optInt("id", i + 1);
                String nombre = objeto.has("nombre") ? objeto.getString("nombre") : objeto.optString("titulo", "Sin nombre");
                String tipo = objeto.has("tipo") ? objeto.getString("tipo") : (objeto.has("anio") ? objeto.getString("anio") : objeto.optString("plataforma", ""));
                String imagen = objeto.optString("imagen", "");

                listaPokemon.add(new Pokemon(id, nombre, tipo, imagen));
            }
            adaptador.notifyDataSetChanged();
        } catch (JSONException e) {
            Log.e("API", "Error leyendo el JSON: " + e.toString());
            Toast.makeText(this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarDesdeLocal() {
        try {
            JSONArray array = new JSONArray(leerRaw(R.raw.datos));
            rellenarLista(array);
        } catch (Exception e) {
            Log.e("MainActivity", "Error al leer datos.json local", e);
            Toast.makeText(this, "Error al cargar los Pokémon desde el JSON local", Toast.LENGTH_LONG).show();
        }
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
