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

public class EditPembeliActivity extends AppCompatActivity {
    private static final String TAG = "EditPembeliActivity";

    // Must be the SAME address as in DataPembeliActivity
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    private EditText edNamaPembeli, edAlamatPembeli, edTelpPembeli;
    private String idPembeli;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pembeli);

        edNamaPembeli = findViewById(R.id.editNamaPembeli);
        edAlamatPembeli = findViewById(R.id.editAlamatPembeli);
        edTelpPembeli = findViewById(R.id.editTelpPembeli);
        Button btnUpdate = findViewById(R.id.tombolupdate);
        Button btnBatal = findViewById(R.id.tombolbatal);

        Intent intent = getIntent();
        idPembeli = intent.getStringExtra("id_pembeli");
        edNamaPembeli.setText(intent.getStringExtra("nama_pembeli"));
        edAlamatPembeli.setText(intent.getStringExtra("alamat"));
        edTelpPembeli.setText(intent.getStringExtra("no_telp"));

        btnUpdate.setOnClickListener(v -> {
            String nama = edNamaPembeli.getText().toString().trim();
            String alamat = edAlamatPembeli.getText().toString().trim();
            String telp = edTelpPembeli.getText().toString().trim();

            if (nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                updateData(idPembeli, nama, alamat, telp);
            }
        });

        btnBatal.setOnClickListener(v -> finish());
    }

    private void updateData(final String id, final String nama, final String alamat, final String telp) {
        String url = BASE_URL + "editpembeli.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(TAG, "Update response: " + response);

                    boolean success;
                    String message;
                    try {
                        JSONObject json = new JSONObject(response);
                        success = json.optInt("status", 0) == 1
                                || json.optBoolean("success", false);
                        message = json.optString("message",
                                success ? "Update berhasil" : "Update gagal");
                    } catch (JSONException e) {
                        // Plain text response; only treat as success if it says so
                        String lower = response.toLowerCase();
                        success = lower.contains("berhasil") || lower.contains("success");
                        message = response;
                    }

                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    if (success) {
                        setResult(RESULT_OK);
                        finish(); // list reloads in onResume()
                    }
                },
                error -> {
                    Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error.toString());
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_pembeli", id);
                params.put("ktp", id);
                params.put("nama_pembeli", nama);
                params.put("nama", nama);
                params.put("alamat", alamat);
                params.put("alamat_pembeli", alamat);
                params.put("no_telp", telp);
                params.put("telp_pembeli", telp);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}