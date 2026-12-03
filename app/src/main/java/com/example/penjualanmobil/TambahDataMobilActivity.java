package com.example.penjualanmobil;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class TambahDataMobilActivity extends AppCompatActivity {
    private static final String TAG = "TambahDataMobil";

    // Change this to the IP of the PC running Laragon/XAMPP
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";
    private static final String URL_TAMBAH = BASE_URL + "tambahmobil.php";
    private static final int MAX_SIDE = 800; // photo is shrunk to this size before upload

    private EditText etKode, etMerek, etTipe, etWarna, etHarga;
    private ImageView imgPreview;
    private Button btnPilih, btnSimpan;

    private String fotoBase64 = "";

    // Opens the phone's gallery / file picker
    private final ActivityResultLauncher<String> pilihFoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) prosesFoto(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_mobil);

        etKode = findViewById(R.id.editkode);
        etMerek = findViewById(R.id.editmerek);
        etTipe = findViewById(R.id.edittype);
        etWarna = findViewById(R.id.editwarna);
        etHarga = findViewById(R.id.editharga);
        imgPreview = findViewById(R.id.imgPreview);
        btnPilih = findViewById(R.id.tombolpilihfoto);
        btnSimpan = findViewById(R.id.tombolsimpan);

        btnPilih.setOnClickListener(v -> pilihFoto.launch("image/*"));
        btnSimpan.setOnClickListener(v -> simpan());
    }

    // Read the chosen image, shrink it, show a preview and turn it into Base64
    private void prosesFoto(Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }

            int sample = 1;
            while (bounds.outWidth / sample > MAX_SIDE * 2 || bounds.outHeight / sample > MAX_SIDE * 2) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) {
                Toast.makeText(this, "Gagal membaca gambar", Toast.LENGTH_SHORT).show();
                return;
            }

            float scale = Math.min(1f, (float) MAX_SIDE / Math.max(bmp.getWidth(), bmp.getHeight()));
            if (scale < 1f) {
                bmp = Bitmap.createScaledBitmap(bmp,
                        Math.round(bmp.getWidth() * scale), Math.round(bmp.getHeight() * scale), true);
            }

            fotoBase64 = encodeBitmapToBase64(bmp);
            imgPreview.setImageBitmap(bmp);
        } catch (Exception e) {
            Log.e(TAG, "Foto error", e);
            Toast.makeText(this, "Gagal memproses gambar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String encodeBitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private void simpan() {
        final String kode = etKode.getText().toString().trim();
        final String merk = etMerek.getText().toString().trim();
        final String type = etTipe.getText().toString().trim();
        final String warna = etWarna.getText().toString().trim();
        final String harga = etHarga.getText().toString().trim();

        if (kode.isEmpty() || merk.isEmpty() || type.isEmpty() || warna.isEmpty()
                || harga.isEmpty() || fotoBase64.isEmpty()) {
            Toast.makeText(this, "Harap isi semua data dan pilih foto", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSimpan.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, URL_TAMBAH,
                response -> {
                    btnSimpan.setEnabled(true);
                    Log.d(TAG, "Response: " + response);
                    boolean success;
                    String message;
                    try {
                        JSONObject json = new JSONObject(response);
                        success = json.optInt("status", 0) == 1 || json.optBoolean("success", false);
                        message = json.optString("message", success ? "Data berhasil disimpan" : "Gagal menyimpan");
                    } catch (JSONException e) {
                        String lower = response.toLowerCase();
                        success = lower.contains("berhasil") || lower.contains("success");
                        message = response;
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    if (success) finish(); // list reloads in onResume()
                },
                error -> {
                    btnSimpan.setEnabled(true);
                    Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("kode_mobil", kode);
                params.put("merk", merk);
                params.put("type", type);
                params.put("warna", warna);
                params.put("harga", harga);
                params.put("foto", fotoBase64);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, 1f)); // photo upload can take longer
        Volley.newRequestQueue(this).add(request);
    }
}