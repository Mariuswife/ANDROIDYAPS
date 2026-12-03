package com.example.penjualanmobil;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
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
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class DataPembeliActivity extends AppCompatActivity {
    private static final String TAG = "DataPembeliActivity";

    // Use the SAME address in every activity
    // Emulator: http://10.0.2.2/penjualanmobil/
    // Real phone: http://192.168.0.26/penjualanmobil/
    private static final String BASE_URL = "http://192.168.0.26/penjualanmobil/";

    Button btnTambah;
    ListView listView;
    ArrayList<String> itemList = new ArrayList<>();
    ArrayList<String> idList = new ArrayList<>();
    ArrayList<JSONObject> dataList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    // Returns the first non-null value among the given keys, or "" if none
    static String pick(JSONObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && !o.isNull(k)) {
                return o.optString(k, "");
            }
        }
        return "";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_pembeli);

        btnTambah = findViewById(R.id.tomboltambah);
        listView = findViewById(R.id.listpembeli);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itemList);

        if (listView != null) {
            listView.setAdapter(adapter);
            listView.setOnItemClickListener((parent, view, position, id) -> showOptionDialog(position));
        }

        if (btnTambah != null) {
            btnTambah.setOnClickListener(v ->
                    startActivity(new Intent(DataPembeliActivity.this, TambahDataPembeliActivity.class)));
        }
    }

    // Reloads the list every time the screen is shown (after add/edit too)
    @Override
    protected void onResume() {
        super.onResume();
        new tampildata().execute();
    }

    // ---------------------------------------------------------------
    // LOAD DATA
    // ---------------------------------------------------------------
    private class tampildata extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(BASE_URL + "tampilpembeli.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Error fetching data: " + e.getMessage());
            }
            return result.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                if (result == null || result.trim().isEmpty()) {
                    Toast.makeText(DataPembeliActivity.this, "Gagal terhubung ke server / kosong", Toast.LENGTH_SHORT).show();
                    return;
                }
                JSONArray jsonArray = new JSONArray(result);
                itemList.clear();
                idList.clear();
                dataList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);

                    String ktp = pick(obj, "ktp", "id_pembeli");
                    String nama = pick(obj, "nama_pembeli", "nama");
                    String alamat = pick(obj, "alamat_pembeli", "alamat");
                    String telp = pick(obj, "telp_pembeli", "no_telp", "no_hp", "nohp");

                    idList.add(ktp);
                    dataList.add(obj);
                    itemList.add("Nama\t" + nama +
                            "\nAlamat\t" + alamat +
                            "\nNo. Telp\t" + telp +
                            "\nKTP\t" + ktp +
                            "\n");
                }
                adapter.notifyDataSetChanged();

            } catch (Exception e) {
                Log.e(TAG, "JSON Parse Error. Response was: " + result, e);
                Toast.makeText(DataPembeliActivity.this, "Response: " + result, Toast.LENGTH_LONG).show();
            }
        }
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
                .setTitle("Detail Pembeli")
                .setMessage(itemList.get(position))
                .setPositiveButton("OK", null)
                .show();
    }

    // ---------------------------------------------------------------
    // EDIT
    // ---------------------------------------------------------------
    private void editItem(int position) {
        JSONObject o = dataList.get(position);

        Intent intent = new Intent(DataPembeliActivity.this, EditPembeliActivity.class);
        intent.putExtra("id_pembeli", idList.get(position));
        intent.putExtra("nama_pembeli", pick(o, "nama_pembeli", "nama"));
        intent.putExtra("alamat", pick(o, "alamat_pembeli", "alamat"));
        intent.putExtra("no_telp", pick(o, "telp_pembeli", "no_telp", "no_hp", "nohp"));
        startActivity(intent); // list reloads in onResume()
    }

    // ---------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------
    private void confirmDelete(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Apakah anda yakin untuk menghapus data ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    Log.d(TAG, "Deleting ktp='" + idList.get(position) + "'");
                    new HapusDataPembeli().execute(idList.get(position));
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private class HapusDataPembeli extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String id = params[0];
            try {
                URL url = new URL(BASE_URL + "hapuspembeli.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                // Send both names so it works whichever one hapuspembeli.php reads
                String postData = "ktp=" + URLEncoder.encode(id, "UTF-8")
                        + "&id_pembeli=" + URLEncoder.encode(id, "UTF-8");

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
                Log.e(TAG, "Delete error: ", e);
                return "{\"status\":0,\"message\":\"Error Menghapus data: " + e.getMessage() + "\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "Delete response: " + result);

            boolean success;
            String message;
            try {
                JSONObject response = new JSONObject(result);
                success = response.optInt("status", 0) == 1;
                message = response.optString("message",
                        success ? "Berhasil dihapus" : "Gagal menghapus data");
            } catch (JSONException e) {
                String lower = result == null ? "" : result.toLowerCase();
                success = lower.contains("berhasil") || lower.contains("success");
                message = (result == null || result.trim().isEmpty()) ? "Server tidak merespon" : result;
            }

            Toast.makeText(DataPembeliActivity.this, message, Toast.LENGTH_LONG).show();
            if (success) {
                new tampildata().execute();
            }
        }
    }
}