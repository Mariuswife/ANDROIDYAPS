package com.example.penjualanmobil;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class MobilAdapter extends BaseAdapter {
    private final Context context;
    private final ArrayList<JSONObject> data;
    private final String fotoBaseUrl; // e.g. http://192.168.0.26/penjualanmobil/foto_mobil/

    public MobilAdapter(Context context, ArrayList<JSONObject> data, String fotoBaseUrl) {
        this.context = context;
        this.data = data;
        this.fotoBaseUrl = fotoBaseUrl;
    }

    private static String pick(JSONObject o, String... keys) {
        for (String k : keys) {
            if (o.has(k) && !o.isNull(k)) return o.optString(k, "");
        }
        return "";
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class Holder {
        ImageView img;
        TextView nama, kode, warna, harga;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Holder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_mobil, parent, false);
            h = new Holder();
            h.img = convertView.findViewById(R.id.imgMobil);
            h.nama = convertView.findViewById(R.id.txtNama);
            h.kode = convertView.findViewById(R.id.txtKode);
            h.warna = convertView.findViewById(R.id.txtWarna);
            h.harga = convertView.findViewById(R.id.txtHarga);
            convertView.setTag(h);
        } else {
            h = (Holder) convertView.getTag();
        }

        JSONObject o = data.get(position);
        String merk = pick(o, "merk", "merek");
        String type = pick(o, "type", "tipe");
        String foto = pick(o, "foto");

        h.nama.setText((merk + " " + type).trim());
        h.kode.setText("Kode: " + pick(o, "kode_mobil", "kode"));
        h.warna.setText("Warna: " + pick(o, "warna"));

        String harga = pick(o, "harga");
        try {
            long n = (long) Double.parseDouble(harga);
            harga = NumberFormat.getInstance(new Locale("id", "ID")).format(n);
        } catch (Exception ignored) {
        }
        h.harga.setText("Rp " + harga);

        if (foto.isEmpty()) {
            h.img.setImageResource(R.mipmap.ic_launcher);
        } else {
            Glide.with(context)
                    .load(fotoBaseUrl + foto)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .centerCrop()
                    .into(h.img);
        }
        return convertView;
    }
}