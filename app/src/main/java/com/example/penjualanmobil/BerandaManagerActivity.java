package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BerandaManagerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_beranda_manager);

        Button btnPenjualan = findViewById(R.id.tombollaporanpenjualan);
        Button btnPembayaran = findViewById(R.id.tombollaporanpembayaran);
        Button btnLogout = findViewById(R.id.tombollogout);


        btnPenjualan.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Laporan Penjualan")
                        .setItems(new CharSequence[]{"Penjualan Cash", "Penjualan Kredit"}, (dialog, which) ->
                                bukaLaporan(which == 0 ? "cash" : "kredit"))
                        .show());


        btnPembayaran.setOnClickListener(v -> bukaLaporan("cicilan"));

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void bukaLaporan(String jenis) {
        Intent intent = new Intent(this, Laporanactivity.class);
        intent.putExtra("jenis", jenis);
        startActivity(intent);
    }
}