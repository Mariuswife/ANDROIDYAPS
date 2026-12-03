package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class EditKreditActivity extends AppCompatActivity {
    private static final String TAG = "EditKreditActivity";
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    private EditText etKode, etKtp, etKodePaket, etKodeMobil, etTgl, etBayar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_kredit);

        etKode = findViewById(R.id.editKodeKredit);
        etKtp = findViewById(R.id.editKtp);
        etKodePaket = findViewById(R.id.editKodePaket);
        etKodeMobil = findViewById(R.id.editKodeMobil);
        etTgl = findViewById(R.id.editTglKredit);
        etBayar = findViewById(R.id.editBayarKredit);
        Button btnUpdate = findViewById(R.id.tombolupdate);
        Button btnBatal = findViewById(R.id.tombolbatal);

        Intent intent = getIntent();
        etKode.setText(intent.getStringExtra("kode_kredit"));
        etKtp.setText(intent.getStringExtra("ktp"));
        etKodePaket.setText(intent.getStringExtra("kode_paket"));
        etKodeMobil.setText(intent.getStringExtra("kode_mobil"));
        etTgl.setText(intent.getStringExtra("tanggal_kredit"));
        etBayar.setText(intent.getStringExtra("bayar_kredit"));

        btnUpdate.setOnClickListener(v -> {
            String kode = etKode.getText().toString().trim();
            String ktp = etKtp.getText().toString().trim();
            String kodePaket = etKodePaket.getText().toString().trim();
            String kodeMobil = etKodeMobil.getText().toString().trim();
            String tgl = etTgl.getText().toString().trim();
            String bayar = etBayar.getText().toString().trim();

            if (kode.isEmpty() || ktp.isEmpty() || kodePaket.isEmpty()
                    || kodeMobil.isEmpty() || tgl.isEmpty() || bayar.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                updateData(kode, ktp, kodePaket, kodeMobil, tgl, bayar);
            }
        });

        btnBatal.setOnClickListener(v -> finish());
    }

    private void updateData(final String kode, final String ktp, final String kodePaket,
                            final String kodeMobil, final String tgl, final String bayar) {
        StringRequest request = new StringRequest(Request.Method.POST, BASE_URL + "editkredit.php",
                response -> {
                    Log.d(TAG, "Update response: " + response);
                    boolean success;
                    String message;
                    try {
                        JSONObject json = new JSONObject(response);
                        success = json.optInt("status", 0) == 1 || json.optBoolean("success", false);
                        message = json.optString("message", success ? "Update berhasil" : "Update gagal");
                    } catch (JSONException e) {
                        String lower = response.toLowerCase();
                        success = lower.contains("berhasil") || lower.contains("success");
                        message = response;
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    if (success) {
                        setResult(RESULT_OK);
                        finish();
                    }
                },
                error -> {
                    Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("kode_kredit", kode);
                params.put("ktp", ktp);
                params.put("kode_paket", kodePaket);
                params.put("kode_mobil", kodeMobil);
                params.put("tanggal_kredit", tgl);
                params.put("bayar_kredit", bayar);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}