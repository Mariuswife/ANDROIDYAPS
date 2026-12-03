package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    Button btnmobil;
    Button btnpembeli;
    Button btnpaket;
    Button btnbelicash;
    Button btnkredit;
    Button btncicilan;
    Button btnlogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnmobil = findViewById(R.id.tombolmobil);
        if (btnmobil != null) {
            btnmobil.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataMobilActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnpembeli = findViewById(R.id.tombolpembeli);
        if (btnpembeli != null) {
            btnpembeli.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataPembeliActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnpaket = findViewById(R.id.tombolpaket);
        if (btnpaket != null) {
            btnpaket.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataPaketActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnbelicash = findViewById(R.id.tombolbeli);
        if (btnbelicash != null) {
            btnbelicash.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataBeliCashActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnkredit = findViewById(R.id.tombolkredit);
        if (btnkredit != null) {
            btnkredit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataBeliKreditActivity.class);
                    startActivity(intent);
                }
            });
        }

        btncicilan = findViewById(R.id.tombolcicilan);
        if (btncicilan != null) {
            btncicilan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, DataBayarCicilanActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnlogout = findViewById(R.id.tombollogout);
        if (btnlogout == null) {
            btnlogout = new Button(this);
            btnlogout.setText("Logout");
            float d = getResources().getDisplayMetrics().density;
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM;
            lp.setMargins((int) (24 * d), 0, (int) (24 * d), (int) (48 * d));
            addContentView(btnlogout, lp);
        }
        btnlogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}