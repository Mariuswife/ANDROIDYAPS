package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataBayarCicilanActivity extends AppCompatActivity {
    private static final String TAG = "DataBayarCicilanActivity";
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    Button btnTambah;
    ListView listView;
    ArrayList<String> itemList = new ArrayList<>();
    ArrayList<String> idList = new ArrayList<>();
    ArrayList<JSONObject> dataList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    // First non-null value among the keys, or ""
    static String pick(JSONObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && !o.isNull(k)) return o.optString(k, "");
        }
        return "";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_pembayarancicilan);

        btnTambah = findViewById(R.id.tomboltambah);
        listView = findViewById(R.id.listbayarcicilan);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itemList);

        if (listView != null) {
            listView.setAdapter(adapter);
            listView.setOnItemClickListener((parent, view, position, id) -> showOptionDialog(position));
        }

        if (btnTambah != null) {
            btnTambah.setOnClickListener(v ->
                    startActivity(new Intent(this, TambahDataBayarCicilanActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        tampilData();
    }

    // ---------------------------------------------------------------
    // LOAD DATA
    // ---------------------------------------------------------------
    private void tampilData() {
        executor.execute(() -> {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(BASE_URL + "tampilcicilan.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) result.append(line);
                reader.close();
                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Fetch error: " + e.getMessage());
            }
            final String finalResult = result.toString();

            handler.post(() -> {
                if (finalResult.trim().isEmpty()) {
                    Toast.makeText(this, "Gagal terhubung ke server / kosong", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    JSONArray arr = new JSONArray(finalResult);
                    itemList.clear();
                    idList.clear();
                    dataList.clear();

                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);

                        String kode = pick(o, "kode_cicilan");
                        String kodeKredit = pick(o, "kode_kredit");
                        String tgl = pick(o, "tanggal_cicilan", "tgl_cicilan");
                        String ke = pick(o, "cicilanke");
                        String jumlah = pick(o, "jumlah_cicilan", "jumlah");
                        String sisa = pick(o, "sisa_cicilan");

                        idList.add(kode);
                        dataList.add(o);
                        itemList.add("Kode Cicilan\t: " + kode +
                                "\nKode Kredit\t: " + kodeKredit +
                                "\nTgl Cicilan\t: " + tgl +
                                "\nCicilan Ke\t: " + ke +
                                "\nJumlah Cicilan\t: Rp " + jumlah +
                                "\nSisa Cicilan\t: Rp " + sisa + "\n");
                    }
                    adapter.notifyDataSetChanged();
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing JSON: " + finalResult, e);
                    Toast.makeText(this, "Response: " + finalResult, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    // ---------------------------------------------------------------
    // OPTION DIALOG
    // ---------------------------------------------------------------
    private void showOptionDialog(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Pilihan aksi")
                .setItems(new CharSequence[]{"Detail", "Edit", "Hapus"}, (dialog, which) -> {
                    switch (which) {
                        case 0: showDetail(position); break;
                        case 1: editItem(position); break;
                        case 2: confirmDelete(position); break;
                    }
                })
                .show();
    }

    private void showDetail(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Detail Bayar Cicilan")
                .setMessage(itemList.get(position))
                .setPositiveButton("OK", null)
                .show();
    }

    private void editItem(int position) {
        JSONObject o = dataList.get(position);
        Intent intent = new Intent(this, EditCicilanActivity.class);
        intent.putExtra("kode_cicilan", idList.get(position));
        intent.putExtra("kode_kredit", pick(o, "kode_kredit"));
        intent.putExtra("tanggal_cicilan", pick(o, "tanggal_cicilan", "tgl_cicilan"));
        intent.putExtra("cicilanke", pick(o, "cicilanke"));
        intent.putExtra("jumlah_cicilan", pick(o, "jumlah_cicilan", "jumlah"));
        intent.putExtra("sisa_cicilan", pick(o, "sisa_cicilan"));
        startActivity(intent); // list reloads in onResume()
    }

    private void confirmDelete(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Apakah anda yakin untuk menghapus data ini?")
                .setPositiveButton("Hapus", (dialog, which) -> hapusData(idList.get(position)))
                .setNegativeButton("Batal", null)
                .show();
    }

    // ---------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------
    private void hapusData(String kode) {
        executor.execute(() -> {
            String response;
            try {
                URL url = new URL(BASE_URL + "hapuscicilan.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os = conn.getOutputStream();
                os.write(("kode_cicilan=" + URLEncoder.encode(kode, "UTF-8")).getBytes("UTF-8"));
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();
                response = sb.toString();
            } catch (Exception e) {
                Log.e(TAG, "Delete error", e);
                response = "{\"status\":0,\"message\":\"Error Menghapus data: " + e.getMessage() + "\"}";
            }

            final String res = response;
            handler.post(() -> {
                Log.d(TAG, "Delete response: " + res);
                boolean success;
                String message;
                try {
                    JSONObject json = new JSONObject(res);
                    success = json.optInt("status", 0) == 1;
                    message = json.optString("message", success ? "Berhasil dihapus" : "Gagal menghapus");
                } catch (JSONException e) {
                    String lower = res.toLowerCase();
                    success = lower.contains("berhasil") || lower.contains("success");
                    message = res.trim().isEmpty() ? "Server tidak merespon" : res;
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                if (success) tampilData();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}