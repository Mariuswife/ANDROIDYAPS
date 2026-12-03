package com.example.penjualanmobil;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class EditMobilActivity extends AppCompatActivity {
    private static final String TAG = "EditMobilActivity";

    // Must be the SAME as in DataMobilActivity
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    EditText edmerk, edType, edWarna, edharga;
    Button btnupdate, btnBatal;
    String kodemobil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_mobil);

        edmerk = findViewById(R.id.editmerk);
        edType = findViewById(R.id.editType);
        edWarna = findViewById(R.id.editWarna);
        edharga = findViewById(R.id.editharga);

        btnupdate = findViewById(R.id.tombolupdate);
        btnBatal = findViewById(R.id.tombolbatal);

        Intent intent = getIntent();
        kodemobil = intent.getStringExtra("kode_mobil");

        edmerk.setText(intent.getStringExtra("merk"));
        edType.setText(intent.getStringExtra("type"));
        edWarna.setText(intent.getStringExtra("warna"));
        edharga.setText(intent.getStringExtra("harga"));

        btnupdate.setOnClickListener(v -> {
            String merk = edmerk.getText().toString().trim();
            String type = edType.getText().toString().trim();
            String warna = edWarna.getText().toString().trim();
            String harga = edharga.getText().toString().trim();

            if (merk.isEmpty() || type.isEmpty() || warna.isEmpty() || harga.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_LONG).show();
            } else {
                new UpdateData().execute(kodemobil, merk, type, warna, harga);
            }
        });

        btnBatal.setOnClickListener(v -> finish());
    }

    private class UpdateData extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String id = params[0];
            String merk = params[1];
            String type = params[2];
            String warna = params[3];
            String harga = params[4];

            try {
                URL url = new URL(BASE_URL + "editmobil.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                // Send both name variants so it works with whichever editmobil.php reads
                String postData =
                        "kode_mobil=" + URLEncoder.encode(id, "UTF-8") +
                                "&kode=" + URLEncoder.encode(id, "UTF-8") +
                                "&merk=" + URLEncoder.encode(merk, "UTF-8") +
                                "&merek=" + URLEncoder.encode(merk, "UTF-8") +
                                "&type=" + URLEncoder.encode(type, "UTF-8") +
                                "&tipe=" + URLEncoder.encode(type, "UTF-8") +
                                "&warna=" + URLEncoder.encode(warna, "UTF-8") +
                                "&harga=" + URLEncoder.encode(harga, "UTF-8");

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(postData);
                writer.flush();
                writer.close();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                conn.disconnect();

                return sb.toString();

            } catch (Exception e) {
                Log.e(TAG, "Update error: ", e);
                return "{\"status\":0,\"message\":\"Error Update: " + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "Update response: " + result);

            boolean success;
            String message;
            try {
                // JSON response: {"status":1,"message":"..."}
                JSONObject response = new JSONObject(result);
                success = response.optInt("status", 0) == 1;
                message = response.optString("message", success ? "Update Berhasil" : "Update Gagal");
            } catch (JSONException e) {
                // Plain text response (e.g. "Data berhasil diubah")
                String lower = result == null ? "" : result.toLowerCase();
                success = lower.contains("berhasil") || lower.contains("success");
                message = (result == null || result.trim().isEmpty()) ? "Server tidak merespon" : result;
            }

            Toast.makeText(EditMobilActivity.this, message, Toast.LENGTH_LONG).show();

            if (success) {
                setResult(RESULT_OK);
                finish(); // DataMobilActivity reloads the list in onResume()
            }
        }
    }
}