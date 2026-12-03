package com.example.penjualanmobil;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TambahDataBeliCashActivity extends AppCompatActivity {
    private static final String TAG = "TambahDataBeliCash";

    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";
    private static final String URL_TAMBAH = BASE_URL + "tambahcash.php";
    private static final String URL_TAMPIL_PEMBELI = BASE_URL + "tampilpembeli.php";
    private static final String URL_TAMPIL_MOBIL = BASE_URL + "tampilmobil.php";

    private EditText etKode, etTgl;
    private Spinner spinnerKtp, spinnerMobil;
    private TextView txtHarga;
    private Button btnSimpan;

    // Text shown in each spinner, and the real value sent to the server
    private final ArrayList<String> ktpLabels = new ArrayList<>();
    private final ArrayList<String> ktpValues = new ArrayList<>();
    private final ArrayList<String> mobilLabels = new ArrayList<>();
    private final ArrayList<String> mobilValues = new ArrayList<>();
    private final ArrayList<String> mobilHarga = new ArrayList<>();

    private ArrayAdapter<String> ktpAdapter;
    private ArrayAdapter<String> mobilAdapter;
    private RequestQueue queue;

    private static String pick(JSONObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && !o.isNull(k)) return o.optString(k, "");
        }
        return "";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_beli_cash);

        etKode = findViewById(R.id.editKodeCash);
        etTgl = findViewById(R.id.editTglCash);
        spinnerKtp = findViewById(R.id.spinnerKtp);
        spinnerMobil = findViewById(R.id.spinnerMobil);
        txtHarga = findViewById(R.id.txtHarga);
        btnSimpan = findViewById(R.id.tombolsimpan);
        queue = Volley.newRequestQueue(this);

        // Each spinner gets its OWN adapter
        ktpAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ktpLabels);
        mobilAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, mobilLabels);
        spinnerKtp.setAdapter(ktpAdapter);
        spinnerMobil.setAdapter(mobilAdapter);

        // Show the car's price when a car is selected
        spinnerMobil.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < mobilHarga.size()) {
                    txtHarga.setText("Harga: Rp " + mobilHarga.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                txtHarga.setText("Harga: -");
            }
        });

        etTgl.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) ->
                    etTgl.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSimpan.setOnClickListener(v -> simpan());

        loadPembeli();
        loadMobil();
    }


    private void loadPembeli() {
        StringRequest request = new StringRequest(Request.Method.GET, URL_TAMPIL_PEMBELI,
                response -> {
                    try {
                        JSONArray arr = new JSONArray(response);
                        ktpLabels.clear();
                        ktpValues.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String ktp = pick(o, "ktp", "id_pembeli");
                            String nama = pick(o, "nama_pembeli", "nama");
                            ktpValues.add(ktp);
                            ktpLabels.add(ktp + " - " + nama);
                        }
                        ktpAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e(TAG, "Pembeli parse error: " + response, e);
                        Toast.makeText(this, "Gagal memuat pembeli: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat pembeli: " + error.getMessage(), Toast.LENGTH_LONG).show());
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }

    private void loadMobil() {
        StringRequest request = new StringRequest(Request.Method.GET, URL_TAMPIL_MOBIL,
                response -> {
                    try {
                        JSONArray arr = new JSONArray(response);
                        mobilLabels.clear();
                        mobilValues.clear();
                        mobilHarga.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String kode = pick(o, "kode_mobil", "kode");
                            String merk = pick(o, "merk", "merek");
                            String type = pick(o, "type", "tipe");
                            String harga = pick(o, "harga");
                            mobilValues.add(kode);
                            mobilHarga.add(harga);
                            mobilLabels.add(kode + " - " + merk + " " + type);
                        }
                        mobilAdapter.notifyDataSetChanged();
                        if (!mobilHarga.isEmpty()) {
                            txtHarga.setText("Harga: Rp " + mobilHarga.get(0));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Mobil parse error: " + response, e);
                        Toast.makeText(this, "Gagal memuat mobil: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat mobil: " + error.getMessage(), Toast.LENGTH_LONG).show());
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }

    private void simpan() {
        final String kode = etKode.getText().toString().trim();
        final String tgl = etTgl.getText().toString().trim();
        int posKtp = spinnerKtp.getSelectedItemPosition();
        int posMobil = spinnerMobil.getSelectedItemPosition();

        if (kode.isEmpty() || tgl.isEmpty() || posKtp < 0 || posMobil < 0
                || posKtp >= ktpValues.size() || posMobil >= mobilValues.size()) {
            Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        final String ktp = ktpValues.get(posKtp);
        final String kodeMobil = mobilValues.get(posMobil);

        StringRequest request = new StringRequest(Request.Method.POST, URL_TAMBAH,
                response -> {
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
                    Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("kode_cash", kode);
                params.put("ktp", ktp);
                params.put("kode_mobil", kodeMobil);
                params.put("tanggal_cash", tgl);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }
}