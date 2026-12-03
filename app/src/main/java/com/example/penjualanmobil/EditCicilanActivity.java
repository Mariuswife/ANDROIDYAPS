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

public class EditCicilanActivity extends AppCompatActivity {
    private static final String TAG = "EditCicilanActivity";
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    private EditText etKode, etKodeKredit, etTgl, etKe, etJumlah, etSisa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_cicilan);

        etKode = findViewById(R.id.editKodeCicilan);
        etKodeKredit = findViewById(R.id.editKodeKredit);
        etTgl = findViewById(R.id.editTglCicilan);
        etKe = findViewById(R.id.editCicilanKe);
        etJumlah = findViewById(R.id.editJumlah);
        etSisa = findViewById(R.id.editSisa);
        Button btnUpdate = findViewById(R.id.tombolupdate);
        Button btnBatal = findViewById(R.id.tombolbatal);

        Intent intent = getIntent();
        etKode.setText(intent.getStringExtra("kode_cicilan"));
        etKodeKredit.setText(intent.getStringExtra("kode_kredit"));
        etTgl.setText(intent.getStringExtra("tanggal_cicilan"));
        etKe.setText(intent.getStringExtra("cicilanke"));
        etJumlah.setText(intent.getStringExtra("jumlah_cicilan"));
        etSisa.setText(intent.getStringExtra("sisa_cicilan"));

        btnUpdate.setOnClickListener(v -> {
            String kode = etKode.getText().toString().trim();
            String kodeKredit = etKodeKredit.getText().toString().trim();
            String tgl = etTgl.getText().toString().trim();
            String ke = etKe.getText().toString().trim();
            String jumlah = etJumlah.getText().toString().trim();
            String sisa = etSisa.getText().toString().trim();

            if (kode.isEmpty() || kodeKredit.isEmpty() || tgl.isEmpty()
                    || ke.isEmpty() || jumlah.isEmpty() || sisa.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                updateData(kode, kodeKredit, tgl, ke, jumlah, sisa);
            }
        });

        btnBatal.setOnClickListener(v -> finish());
    }

    private void updateData(final String kode, final String kodeKredit, final String tgl,
                            final String ke, final String jumlah, final String sisa) {
        StringRequest request = new StringRequest(Request.Method.POST, BASE_URL + "editcicilan.php",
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
                params.put("kode_cicilan", kode);
                params.put("kode_kredit", kodeKredit);
                params.put("tanggal_cicilan", tgl);
                params.put("cicilanke", ke);
                params.put("jumlah_cicilan", jumlah);
                params.put("sisa_cicilan", sisa);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}