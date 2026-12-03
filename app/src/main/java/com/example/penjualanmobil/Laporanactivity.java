package com.example.penjualanmobil;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class Laporanactivity extends AppCompatActivity {
    private static final String TAG = "Laporanactivity";


    private static final String URL_LAPORAN = "http://192.168.0.26/penjualanmobil/laporan.php";

    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    private String jenis;
    private Spinner spinnerPeriode;
    private EditText etTanggal;
    private Button btnTampil;
    private TextView txtJudul, txtTotal;
    private ListView listView;

    private final ArrayList<String> itemList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private RequestQueue queue;

    private int year, month; // month: 1..12

    private static String pick(JSONObject o, String key) {
        return (o.has(key) && !o.isNull(key)) ? o.optString(key, "") : "";
    }

    private static long angka(String s) {
        try {
            return (long) Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static String rp(long n) {
        return "Rp " + NumberFormat.getInstance(new Locale("id", "ID")).format(n);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan);

        jenis = getIntent().getStringExtra("jenis");
        if (jenis == null) jenis = "cash";

        txtJudul = findViewById(R.id.txtJudul);
        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        etTanggal = findViewById(R.id.editTanggal);
        btnTampil = findViewById(R.id.tomboltampil);
        txtTotal = findViewById(R.id.txtTotal);
        listView = findViewById(R.id.listLaporan);
        queue = Volley.newRequestQueue(this);

        switch (jenis) {
            case "kredit": txtJudul.setText("Laporan Penjualan Kredit"); break;
            case "cicilan": txtJudul.setText("Laporan Pembayaran Cicilan"); break;
            default: txtJudul.setText("Laporan Penjualan Cash");
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itemList);
        listView.setAdapter(adapter);

        // Bulanan / Tahunan
        ArrayAdapter<String> periodeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"Bulanan", "Tahunan"});
        spinnerPeriode.setAdapter(periodeAdapter);

        Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH) + 1;

        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateTanggalText();
                loadData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etTanggal.setOnClickListener(v -> showPeriodDialog());
        btnTampil.setOnClickListener(v -> loadData());

        updateTanggalText();
    }

    private boolean isBulanan() {
        return spinnerPeriode.getSelectedItemPosition() == 0;
    }

    private void updateTanggalText() {
        if (isBulanan()) {
            etTanggal.setText(BULAN[month - 1] + " " + year);
        } else {
            etTanggal.setText(String.valueOf(year));
        }
    }

    // Month + year chooser (Bulanan) or year chooser (Tahunan)
    private void showPeriodDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);

        final NumberPicker npMonth = new NumberPicker(this);
        npMonth.setMinValue(1);
        npMonth.setMaxValue(12);
        npMonth.setDisplayedValues(BULAN);
        npMonth.setValue(month);

        final NumberPicker npYear = new NumberPicker(this);
        npYear.setMinValue(2000);
        npYear.setMaxValue(2100);
        npYear.setValue(year);

        if (isBulanan()) layout.addView(npMonth);
        layout.addView(npYear);

        new AlertDialog.Builder(this)
                .setTitle(isBulanan() ? "Pilih bulan dan tahun" : "Pilih tahun")
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    month = npMonth.getValue();
                    year = npYear.getValue();
                    updateTanggalText();
                    loadData();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void loadData() {
        final String periode = isBulanan() ? "bulanan" : "tahunan";
        final String tanggal = isBulanan()
                ? String.format(Locale.US, "%04d-%02d", year, month)
                : String.format(Locale.US, "%04d", year);

        StringRequest request = new StringRequest(Request.Method.POST, URL_LAPORAN,
                response -> tampilkan(response),
                error -> Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("jenis", jenis);
                params.put("periode", periode);
                params.put("tanggal", tanggal);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        queue.add(request);
    }

    private void tampilkan(String response) {
        Log.d(TAG, "Response: " + response);
        try {
            String r = response.trim();
            if (!r.startsWith("[")) {
                // an error object from the server
                JSONObject err = new JSONObject(r);
                Toast.makeText(this, err.optString("message", "Gagal memuat laporan"), Toast.LENGTH_LONG).show();
                return;
            }

            JSONArray arr = new JSONArray(r);
            itemList.clear();
            long total = 0;

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String nama = pick(o, "nama_pembeli");
                String mobil = (pick(o, "merk") + " " + pick(o, "type")).trim();

                if (jenis.equals("kredit")) {
                    long bayar = angka(pick(o, "bayar_kredit"));
                    total += bayar;
                    itemList.add("Kode Kredit\t: " + pick(o, "kode_kredit") +
                            "\nPembeli\t\t: " + nama + " (" + pick(o, "ktp") + ")" +
                            "\nMobil\t\t: " + mobil + " (" + pick(o, "kode_mobil") + ")" +
                            "\nPaket\t\t: " + pick(o, "kode_paket") +
                            "\nTanggal\t\t: " + pick(o, "tanggal_kredit") +
                            "\nCicilan/bulan\t: " + rp(bayar) + "\n");
                } else if (jenis.equals("cicilan")) {
                    long jumlah = angka(pick(o, "jumlah_cicilan"));
                    total += jumlah;
                    itemList.add("Kode Cicilan\t: " + pick(o, "kode_cicilan") +
                            "\nKode Kredit\t: " + pick(o, "kode_kredit") +
                            "\nPembeli\t\t: " + nama +
                            "\nTanggal\t\t: " + pick(o, "tanggal_cicilan") +
                            "\nCicilan ke\t: " + pick(o, "cicilanke") +
                            "\nJumlah\t\t: " + rp(jumlah) +
                            "\nSisa\t\t: " + rp(angka(pick(o, "sisa_cicilan"))) + "\n");
                } else {
                    long bayar = angka(pick(o, "cash_bayar"));
                    total += bayar;
                    itemList.add("Kode Cash\t: " + pick(o, "kode_cash") +
                            "\nPembeli\t\t: " + nama + " (" + pick(o, "ktp") + ")" +
                            "\nMobil\t\t: " + mobil + " (" + pick(o, "kode_mobil") + ")" +
                            "\nTanggal\t\t: " + pick(o, "cash_tgl") +
                            "\nBayar\t\t: " + rp(bayar) + "\n");
                }
            }

            adapter.notifyDataSetChanged();
            txtTotal.setText("Total: " + rp(total) + "  (" + arr.length() + " data)");

            if (arr.length() == 0) {
                Toast.makeText(this, "Tidak ada data pada periode ini", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e(TAG, "Parse error: " + response, e);
            Toast.makeText(this, "Response: " + response, Toast.LENGTH_LONG).show();
        }
    }
}