package com.example.mrpotato;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity utama aplikasi MrPotato yang mengatur visibilitas bagian tubuh
 * melalui CheckBox, menampilkan Toast dan Log.d, serta mencatat siklus hidup.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MrPotatoActivity";

    // Konstanta kunci penyimpanan status CheckBox saat rotasi layar
    private static final String KEY_ARMS = "key_arms";
    private static final String KEY_EARS = "key_ears";
    private static final String KEY_EYES = "key_eyes";
    private static final String KEY_EYEBROWS = "key_eyebrows";
    private static final String KEY_GLASSES = "key_glasses";
    private static final String KEY_HAT = "key_hat";
    private static final String KEY_MOUTH = "key_mouth";
    private static final String KEY_MUSTACHE = "key_mustache";
    private static final String KEY_NOSE = "key_nose";
    private static final String KEY_SHOES = "key_shoes";

    // Komponen identitas
    private ImageView ivProfile;
    private TextView tvName;
    private TextView tvNim;

    // ImageView bagian tubuh MrPotato (ivBody selalu tampil)
    private ImageView ivBody, ivArms, ivEars, ivEyes, ivEyebrows, ivGlasses;
    private ImageView ivHat, ivMouth, ivMustache, ivNose, ivShoes;

    // CheckBox untuk 10 bagian tubuh selain badan
    private CheckBox cbArms, cbEars, cbEyes, cbEyebrows, cbGlasses;
    private CheckBox cbHat, cbMouth, cbMustache, cbNose, cbShoes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate dipanggil");

        // Mengambil referensi seluruh View dari layout XML
        bindViews();

        // Mengatur kondisi awal (semua tercentang & tampil) atau memulihkan status tersimpan
        initState(savedInstanceState);

        // Memasang listener pada setiap CheckBox
        setupListeners();
    }

    /**
     * Menghubungkan seluruh komponen identitas, ImageView, dan CheckBox via findViewById.
     */
    private void bindViews() {
        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvName);
        tvNim = findViewById(R.id.tvNim);

        ivBody = findViewById(R.id.ivBody);
        ivArms = findViewById(R.id.ivArms);
        ivEars = findViewById(R.id.ivEars);
        ivEyes = findViewById(R.id.ivEyes);
        ivEyebrows = findViewById(R.id.ivEyebrows);
        ivGlasses = findViewById(R.id.ivGlasses);
        ivHat = findViewById(R.id.ivHat);
        ivMouth = findViewById(R.id.ivMouth);
        ivMustache = findViewById(R.id.ivMustache);
        ivNose = findViewById(R.id.ivNose);
        ivShoes = findViewById(R.id.ivShoes);

        cbArms = findViewById(R.id.cbArms);
        cbEars = findViewById(R.id.cbEars);
        cbEyes = findViewById(R.id.cbEyes);
        cbEyebrows = findViewById(R.id.cbEyebrows);
        cbGlasses = findViewById(R.id.cbGlasses);
        cbHat = findViewById(R.id.cbHat);
        cbMouth = findViewById(R.id.cbMouth);
        cbMustache = findViewById(R.id.cbMustache);
        cbNose = findViewById(R.id.cbNose);
        cbShoes = findViewById(R.id.cbShoes);
    }

    /**
     * Mengatur keadaan awal (semua CheckBox tercentang) atau memulihkan state
     * setelah perubahan konfigurasi seperti rotasi potret/lanskap.
     */
    private void initState(Bundle savedInstanceState) {
        if (ivBody != null) {
            ivBody.setVisibility(View.VISIBLE);
        }

        boolean armsChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_ARMS, true);
        boolean earsChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_EARS, true);
        boolean eyesChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_EYES, true);
        boolean eyebrowsChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_EYEBROWS, true);
        boolean glassesChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_GLASSES, true);
        boolean hatChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_HAT, true);
        boolean mouthChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_MOUTH, true);
        boolean mustacheChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_MUSTACHE, true);
        boolean noseChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_NOSE, true);
        boolean shoesChecked = savedInstanceState == null || savedInstanceState.getBoolean(KEY_SHOES, true);

        applyPartState(cbArms, ivArms, armsChecked, null);
        applyPartState(cbEars, ivEars, earsChecked, null);
        applyPartState(cbEyes, ivEyes, eyesChecked, null);
        applyPartState(cbEyebrows, ivEyebrows, eyebrowsChecked, null);
        applyPartState(cbGlasses, ivGlasses, glassesChecked, null);
        applyPartState(cbHat, ivHat, hatChecked, null);
        applyPartState(cbMouth, ivMouth, mouthChecked, null);
        applyPartState(cbMustache, ivMustache, mustacheChecked, null);
        applyPartState(cbNose, ivNose, noseChecked, null);
        applyPartState(cbShoes, ivShoes, shoesChecked, null);
    }

    /**
     * Memasang listener perubahan status pada seluruh CheckBox bagian tubuh.
     */
    private void setupListeners() {
        bindPartToggle(cbArms, ivArms, "Tangan");
        bindPartToggle(cbEars, ivEars, "Telinga");
        bindPartToggle(cbEyes, ivEyes, "Mata");
        bindPartToggle(cbEyebrows, ivEyebrows, "Alis");
        bindPartToggle(cbGlasses, ivGlasses, "Kacamata");
        bindPartToggle(cbHat, ivHat, "Topi");
        bindPartToggle(cbMouth, ivMouth, "Mulut");
        bindPartToggle(cbMustache, ivMustache, "Kumis");
        bindPartToggle(cbNose, ivNose, "Hidung");
        bindPartToggle(cbShoes, ivShoes, "Sepatu");
    }

    private void bindPartToggle(CheckBox checkBox, ImageView imageView, String partLabel) {
        if (checkBox == null || imageView == null) {
            return;
        }
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                applyPartState(checkBox, imageView, isChecked, partLabel)
        );
    }

    private void applyPartState(CheckBox checkBox, ImageView imageView, boolean isChecked, String partLabel) {
        if (checkBox != null && checkBox.isChecked() != isChecked) {
            checkBox.setChecked(isChecked);
        }
        if (imageView != null) {
            imageView.setVisibility(isChecked ? View.VISIBLE : View.INVISIBLE);
        }
        if (partLabel != null) {
            String statusText = isChecked ? "ditampilkan" : "disembunyikan";
            Toast.makeText(this, partLabel + " " + statusText, Toast.LENGTH_SHORT).show();
            Log.d(TAG, partLabel + " -> " + (isChecked ? "VISIBLE" : "INVISIBLE"));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (cbArms != null) outState.putBoolean(KEY_ARMS, cbArms.isChecked());
        if (cbEars != null) outState.putBoolean(KEY_EARS, cbEars.isChecked());
        if (cbEyes != null) outState.putBoolean(KEY_EYES, cbEyes.isChecked());
        if (cbEyebrows != null) outState.putBoolean(KEY_EYEBROWS, cbEyebrows.isChecked());
        if (cbGlasses != null) outState.putBoolean(KEY_GLASSES, cbGlasses.isChecked());
        if (cbHat != null) outState.putBoolean(KEY_HAT, cbHat.isChecked());
        if (cbMouth != null) outState.putBoolean(KEY_MOUTH, cbMouth.isChecked());
        if (cbMustache != null) outState.putBoolean(KEY_MUSTACHE, cbMustache.isChecked());
        if (cbNose != null) outState.putBoolean(KEY_NOSE, cbNose.isChecked());
        if (cbShoes != null) outState.putBoolean(KEY_SHOES, cbShoes.isChecked());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart dipanggil");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume dipanggil");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause dipanggil");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop dipanggil");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy dipanggil");
    }
}