package com.example.tema9;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ImageView ivImagen;
    private TextView tvTitulo, tvSubtitulo, tvError;
    private RequestQueue cola;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetalle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ivImagen = findViewById(R.id.ivDetalleImagen);
        tvTitulo = findViewById(R.id.tvDetalleTitulo);
        tvSubtitulo = findViewById(R.id.tvDetalleSubtitulo);
        tvError = findViewById(R.id.tvDetalleError);

        cola = Volley.newRequestQueue(this);

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        String nombreExtra = getIntent().getStringExtra("nombre");
        String tipoExtra = getIntent().getStringExtra("tipo");
        String imagenExtra = getIntent().getStringExtra("imagen");

        if (nombreExtra != null && !nombreExtra.isEmpty()) {
            mostrarDatos(nombreExtra, tipoExtra, imagenExtra);
        } else if (id != -1) {
            cargarDetalle(id);
        } else {
            tvError.setText("No se ha recibido ningún ID");
            tvError.setVisibility(View.VISIBLE);
        }
    }

    private void cargarDetalle(int id) {
        String url = Uri.parse("http://10.0.2.2/api/ver.php").buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();

        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        String titulo = response.has("titulo") ? response.getString("titulo") : response.optString("nombre", "Sin título");
                        String subtitulo = response.has("plataforma") ? response.getString("plataforma") : (response.has("tipo") ? response.getString("tipo") : response.optString("anio", ""));
                        String imagen = response.optString("imagen", "");

                        mostrarDatos(titulo, subtitulo, imagen);

                    } catch (JSONException e) {
                        Log.e("API", "Error leyendo el JSON del detalle: " + e.toString());
                        tvError.setText("Error al leer los datos de detalle");
                        tvError.setVisibility(View.VISIBLE);
                    }
                },
                error -> {
                    Log.e("API", "Error al pedir el detalle: " + error.toString());
                    String nombreExtra = getIntent().getStringExtra("nombre");
                    String tipoExtra = getIntent().getStringExtra("tipo");
                    String imagenExtra = getIntent().getStringExtra("imagen");
                    if (nombreExtra != null && !nombreExtra.isEmpty()) {
                        mostrarDatos(nombreExtra, tipoExtra, imagenExtra);
                    } else {
                        tvError.setText("No se ha podido conectar con el servidor");
                        tvError.setVisibility(View.VISIBLE);
                    }
                });

        cola.add(peticion);
    }

    private void mostrarDatos(String titulo, String subtitulo, String imagen) {
        tvTitulo.setText(titulo);
        tvSubtitulo.setText(subtitulo);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titulo);
        }

        Glide.with(this)
                .load(imagen)
                .into(ivImagen);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
