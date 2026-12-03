package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class TambahDataPaketActivity extends AppCompatActivity {
    EditText etkode, etuangmuka, etbunga, ettenor;
    Button btnsimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_data_paket);

        etkode = findViewById(R.id.editkodepaket);
        etuangmuka = findViewById(R.id.editdp);
        etbunga = findViewById(R.id.editbunga);
        ettenor = findViewById(R.id.editlamatenor);
        btnsimpan = findViewById(R.id.tombolsimpan);

        if (btnsimpan != null) {
            btnsimpan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String kode = etkode.getText().toString().trim();
                    String uangMuka = etuangmuka.getText().toString().trim();
                    String bunga = etbunga.getText().toString().trim();
                    String tenor = ettenor.getText().toString().trim();

                    if (kode.isEmpty() || uangMuka.isEmpty() || bunga.isEmpty() || tenor.isEmpty()) {
                        Toast.makeText(TambahDataPaketActivity.this, "Harap isi semua data", Toast.LENGTH_LONG).show();
                    } else {
                        simpandata(kode, uangMuka, bunga, tenor);
                    }
                }
            });
        }
    }

    private void simpandata(final String kode, final String uangMuka, final String bunga, final String tenor) {
        String url = "http://192.168.0.26/penjualanmobil/tambahpaket.php";
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    boolean success = jsonObject.optBoolean("success", false);
                    String message = jsonObject.optString("message", "");
                    Toast.makeText(TambahDataPaketActivity.this, message, Toast.LENGTH_LONG).show();
                    if (success) {
                        startActivity(new Intent(TambahDataPaketActivity.this, DataPaketActivity.class));
                        finish();
                    }
                } catch (JSONException e) {
                    if (response.contains("berhasil") || response.contains("\"success\":true")) {
                        startActivity(new Intent(TambahDataPaketActivity.this, DataPaketActivity.class));
                        finish();
                    } else {
                        Toast.makeText(TambahDataPaketActivity.this, "Format respon tidak valid: " + response, Toast.LENGTH_LONG).show();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String cause = "Gagal terhubung ke server";
                if (error.networkResponse != null) {
                    cause = "Status HTTP Error: " + error.networkResponse.statusCode;
                } else if (error.getCause() != null) {
                    cause = error.getCause().getMessage();
                } else if (error.getMessage() != null) {
                    cause = error.getMessage();
                }
                Toast.makeText(TambahDataPaketActivity.this, cause, Toast.LENGTH_LONG).show();
                Log.e("Volley Error", error.toString());
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("kode_paket", kode);
                params.put("uang_muka", uangMuka);
                params.put("harga_paket", uangMuka);
                params.put("bunga_cicilan", bunga);
                params.put("bunga", bunga);
                params.put("tenor", tenor);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}


