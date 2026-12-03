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

public class TambahDataBayarCicilanActivity extends AppCompatActivity {
    private static final String TAG = "TambahBayarCicilan";

    // Change this to the IP of the PC running Laragon/XAMPP
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";
    private static final String URL_TAMBAH = BASE_URL + "tambahcicilan.php";
    private static final String URL_KREDIT = BASE_URL + "tampilkredithitung.php";

    private EditText etKode, etTgl, etKe, etJumlah, etSisaKe, etSisa;
    private Spinner spinnerKredit;
    private Button btnSimpan;

    // Parallel lists: one entry per active credit
    private final ArrayList<String> kreditLabels = new ArrayList<>();
    private final ArrayList<String> kreditKode = new ArrayList<>();
    private final ArrayList<String> kreditKe = new ArrayList<>();
    private final ArrayList<String> kreditJumlah = new ArrayList<>();
    private final ArrayList<String> kreditSisaKe = new ArrayList<>();
    private final ArrayList<String> kreditSisa = new ArrayList<>();

    private ArrayAdapter<String> kreditAdapter;
    private RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_bayar_cicilan);

        etKode = findViewById(R.id.editKodeCicilan);
        etTgl = findViewById(R.id.editTglCicilan);
        etKe = findViewById(R.id.editCicilanKe);
        etJumlah = findViewById(R.id.editJumlah);
        etSisaKe = findViewById(R.id.editSisaKe);
        etSisa = findViewById(R.id.editSisa);
        spinnerKredit = findViewById(R.id.spinnerKodeKredit);
        btnSimpan = findViewById(R.id.tombolsimpan);
        queue = Volley.newRequestQueue(this);

        kreditAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kreditLabels);
        spinnerKredit.setAdapter(kreditAdapter);

        // Auto-fill the read-only fields when a credit is selected
        spinnerKredit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                isiOtomatis(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Date picker
        etTgl.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) ->
                    etTgl.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSimpan.setOnClickListener(v -> simpan());

        loadKredit();
    }

    private void isiOtomatis(int position) {
        if (position < 0 || position >= kreditKode.size()) return;
        etKe.setText(kreditKe.get(position));
        etJumlah.setText(kreditJumlah.get(position));
        etSisaKe.setText(kreditSisaKe.get(position));
        etSisa.setText(kreditSisa.get(position));
    }

    // ---------------------------------------------------------------
    // LOAD ACTIVE CREDITS (with the next installment already worked out)
    // ---------------------------------------------------------------
    private void loadKredit() {
        StringRequest request = new StringRequest(Request.Method.GET, URL_KREDIT,
                response -> {
                    try {
                        JSONArray arr = new JSONArray(response);
                        kreditLabels.clear();
                        kreditKode.clear();
                        kreditKe.clear();
                        kreditJumlah.clear();
                        kreditSisaKe.clear();
                        kreditSisa.clear();

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String kode = o.optString("kode_kredit", "");
                            kreditKode.add(kode);
                            kreditKe.add(o.optString("cicilan_ke", ""));
                            kreditJumlah.add(o.optString("jumlah_cicilan", ""));
                            kreditSisaKe.add(o.optString("sisa_ke", ""));
                            kreditSisa.add(o.optString("sisa_cicilan", ""));
                            kreditLabels.add(kode + " - cicilan ke " + o.optString("cicilan_ke", "")
                                    + " dari " + o.optString("tenor", ""));
                        }
                        kreditAdapter.notifyDataSetChanged();

                        if (kreditKode.isEmpty()) {
                            Toast.makeText(this, "Tidak ada kredit yang belum lunas", Toast.LENGTH_LONG).show();
                        } else {
                            isiOtomatis(0);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Kredit parse error: " + response, e);
                        Toast.makeText(this, "Gagal memuat kredit: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat kredit: " + error.getMessage(), Toast.LENGTH_LONG).show());
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }

    // ---------------------------------------------------------------
    // SAVE
    // ---------------------------------------------------------------
    private void simpan() {
        final String kode = etKode.getText().toString().trim();
        final String tgl = etTgl.getText().toString().trim();
        int pos = spinnerKredit.getSelectedItemPosition();

        if (kode.isEmpty() || tgl.isEmpty() || pos < 0 || pos >= kreditKode.size()) {
            Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        final String kodeKredit = kreditKode.get(pos);
        final String ke = etKe.getText().toString().trim();
        final String jumlah = etJumlah.getText().toString().trim();
        final String sisa = etSisa.getText().toString().trim();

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
                params.put("kode_cicilan", kode);
                params.put("kode_kredit", kodeKredit);
                params.put("tanggal_cicilan", tgl);
                params.put("cicilanke", ke);
                params.put("jumlah_cicilan", jumlah);
                params.put("sisa_cicilan", sisa); // the server recalculates these three
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }
}