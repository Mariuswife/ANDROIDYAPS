package com.example.penjualanmobil;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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

public class DataPaketActivity extends AppCompatActivity {
    private static final String TAG = "DataPaketActivity";
    private static final String FETCH_URL = "http://192.168.0.26/penjualanmobil/tampilpaket.php";
    private static final String DELETE_URL = "http://192.168.0.26/penjualanmobil/hapuspaket.php";

    Button btndatapaket;
    ListView listView;
    ArrayList<String> itemList;
    ArrayList<String> idList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_datapaket);

        btndatapaket = findViewById(R.id.tomboltambah);
        listView = findViewById(R.id.listpaket);
        itemList = new ArrayList<>();
        idList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itemList);

        if (listView != null) {
            listView.setAdapter(adapter);
            listView.setOnItemClickListener((parent, view, position, id) -> showOptionDialog(position));
        }

        if (btndatapaket != null) {
            btndatapaket.setOnClickListener(v -> {
                Intent intent = new Intent(DataPaketActivity.this, TambahDataPaketActivity.class);
                startActivity(intent);
            });
        }

        new tampildata().execute();
    }

    private class tampildata extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(FETCH_URL);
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
                Log.e(TAG, "Fetch Error: ", e);
            }
            return result.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                if (result == null || result.trim().isEmpty()) {
                    Log.e(TAG, "Response from server is empty or null");
                    Toast.makeText(DataPaketActivity.this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONArray jsonArray = new JSONArray(result);
                itemList.clear();
                idList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    String kode = obj.optString("kode_paket", "");
                    String uangMuka = obj.optString("uang_muka", obj.optString("harga_paket", obj.optString("dp", "0")));
                    String bunga = obj.optString("bunga_cicilan", obj.optString("bunga", "0"));
                    String tenor = obj.optString("tenor", "0");

                    idList.add(kode);
                    itemList.add("Kode Paket\t" + kode +
                            "\nUang Muka\t" + uangMuka +
                            "\nBunga\t" + bunga + "%" +
                            "\nTenor\t" + tenor + " bulan" +
                            "\n\n");
                }

                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            } catch (Exception e) {
                Log.e(TAG, "JSON Parse Error. Response: " + result, e);
                Toast.makeText(DataPaketActivity.this, "Format data tidak valid", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showOptionDialog(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Pilihan aksi")
                .setItems(new CharSequence[]{"Detail", "Edit", "Hapus"}, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showDetail(position);
                            break;
                        case 1:
                            editItem(position);
                            break;
                        case 2:
                            ConfirmDelete(position);
                            break;
                    }
                }).show();
    }

    private void showDetail(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Detail Paket")
                .setMessage(itemList.get(position))
                .setPositiveButton("OK", null)
                .show();
    }

    public static final int REQUEST_EDIT = 1;

    private void editItem(int position) {
        Intent intent = new Intent(DataPaketActivity.this, EditPaketActivity.class);
        intent.putExtra("kode_paket", idList.get(position));
        String[] lines = itemList.get(position).split("\n");
        if (lines.length >= 4) {
            intent.putExtra("uang_muka", lines[1].replace("Uang Muka\t", "").trim());
            intent.putExtra("harga_paket", lines[1].replace("Uang Muka\t", "").trim());
            intent.putExtra("bunga_cicilan", lines[2].replace("Bunga\t", "").replace("%", "").trim());
            intent.putExtra("bunga", lines[2].replace("Bunga\t", "").replace("%", "").trim());
            intent.putExtra("tenor", lines[3].replace("Tenor\t", "").replace(" bulan", "").trim());
        }
        startActivityForResult(intent, REQUEST_EDIT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK) {
            new tampildata().execute();
        }
    }

    private void ConfirmDelete(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Apakah anda yakin untuk Menghapus data ini?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteItem(position))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteItem(int position) {
        String id = idList.get(position);
        new HapusDataPaket().execute(id, String.valueOf(position));
    }

    private class HapusDataPaket extends AsyncTask<String, Void, String> {
        int positionToDelete;

        @Override
        protected String doInBackground(String... params) {
            String Id = params[0];
            positionToDelete = Integer.parseInt(params[1]);
            try {
                URL url = new URL(DELETE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                String postData = "kode_paket=" + URLEncoder.encode(Id, "UTF-8");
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
                Log.e(TAG, "Delete Error: ", e);
                return "{\"status\":0,\"message\":\"Error Menghapus data\"}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject response = new JSONObject(result);
                int status = response.optInt("status", 0);
                if (status == 1) {
                    itemList.remove(positionToDelete);
                    idList.remove(positionToDelete);
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                    Toast.makeText(DataPaketActivity.this, "Data Berhasil Dihapus", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DataPaketActivity.this, "Gagal Menghapus Data", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Log.e(TAG, "Delete JSON error: ", e);
            }
        }
    }
}