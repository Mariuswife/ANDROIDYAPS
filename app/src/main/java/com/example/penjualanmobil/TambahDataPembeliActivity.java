package com.example.penjualanmobil;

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

public class TambahDataPembeliActivity extends AppCompatActivity {
    private static final String TAG = "TambahDataPembeli";

    // Must be the SAME address as in DataPembeliActivity
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    EditText etktp, etnama, etalamat, ettelp;
    Button btnsimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_data_pembeli);

        etktp = findViewById(R.id.editktp);
        etnama = findViewById(R.id.editnama);
        etalamat = findViewById(R.id.editalamat);
        ettelp = findViewById(R.id.editnohp);
        btnsimpan = findViewById(R.id.tombolsimpan);

        if (btnsimpan != null) {
            btnsimpan.setOnClickListener(v -> {
                String ktp = etktp.getText().toString().trim();
                String nama = etnama.getText().toString().trim();
                String alamat = etalamat.getText().toString().trim();
                String telp = ettelp.getText().toString().trim();

                if (ktp.isEmpty() || nama.isEmpty() || alamat.isEmpty() || telp.isEmpty()) {
                    Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_LONG).show();
                } else {
                    simpandata(ktp, nama, alamat, telp);
                }
            });
        }
    }

    private void simpandata(final String ktp, final String nama, final String alamat, final String telp) {
        String url = BASE_URL + "tambahpembeli.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(TAG, "Response: " + response);

                    boolean success;
                    String message;
                    try {
                        // Accepts {"success":true}, {"status":1} or {"status":"success"}
                        JSONObject json = new JSONObject(response);
                        success = json.optBoolean("success", false)
                                || json.optInt("status", 0) == 1
                                || "success".equalsIgnoreCase(json.optString("status", ""));
                        message = json.optString("message",
                                success ? "Data berhasil disimpan" : "Gagal menyimpan data");
                    } catch (JSONException e) {
                        // Plain text response
                        String lower = response.toLowerCase();
                        success = lower.contains("berhasil") || lower.contains("success");
                        message = response;
                    }

                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    if (success) {
                        finish(); // DataPembeliActivity reloads in onResume()
                    }
                },
                error -> {
                    String cause = "Gagal terhubung ke server";
                    if (error.networkResponse != null) {
                        cause = "Status HTTP Error: " + error.networkResponse.statusCode;
                    } else if (error.getMessage() != null) {
                        cause = error.getMessage();
                    }
                    Toast.makeText(this, cause, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error.toString());
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("ktp", ktp);
                params.put("id_pembeli", ktp);
                params.put("nama_pembeli", nama);
                params.put("nama", nama);
                params.put("alamat_pembeli", alamat);
                params.put("alamat", alamat);
                params.put("telp_pembeli", telp);
                params.put("no_telp", telp);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}