package com.example.penjualanmobil;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";


    private static final String URL_LOGIN = "http://192.168.0.26/penjualanmobil/login.php";

    private EditText etUsername, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.editUsername);
        etPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.tombollogin);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                login(username, password);
            }
        });
    }

    private void login(final String username, final String password) {
        btnLogin.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, URL_LOGIN,
                response -> {
                    btnLogin.setEnabled(true);
                    Log.d(TAG, "Response: " + response);
                    try {
                        JSONObject json = new JSONObject(response);
                        int status = json.optInt("status", 0);
                        String message = json.optString("message", "");

                        if (status == 1) {
                            int level = json.optInt("level", 0);
                            Intent intent;
                            if (level == 1) {
                                intent = new Intent(this, MainActivity.class);          // Sales home
                            } else if (level == 2) {
                                intent = new Intent(this, BerandaManagerActivity.class); // Manager home
                            } else {
                                Toast.makeText(this, "Level user tidak dikenal", Toast.LENGTH_LONG).show();
                                return;
                            }
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, message.isEmpty() ? "Login gagal" : message,
                                    Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Parse error: " + response, e);
                        Toast.makeText(this, "Response: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnLogin.setEnabled(true);
                    Toast.makeText(this, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Volley Error: " + error);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        Volley.newRequestQueue(this).add(request);
    }
}