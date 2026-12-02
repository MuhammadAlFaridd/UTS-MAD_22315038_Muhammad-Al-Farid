package com.example.mrpotato;

import android.os.Bundle;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 - Activity utama aplikasi MrPotato yang mengatur visibilitas bagian tubuh
 - karakter menggunakan CheckBox, menyimpan state saat rotasi layar, serta
 - mencatat umpan balik Toast dan Logcat.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MrPotatoActivity";
    private static final String KEY_CHECKED_STATES = "checked_states";

    private CheckBox cbSelectAll;
    private TextView tvVisibleCount;
    private Toast currentToast;

    // Urutan ID CheckBox, ImageView, dan partLabels harus sejajar berdasarkan indeks
    private final int[] checkBoxIds = {
            R.id.cbArms,
            R.id.cbEars,
            R.id.cbEyes,
            R.id.cbEyebrows,
            R.id.cbGlasses,
            R.id.cbHat,
            R.id.cbMouth,
            R.id.cbMustache,
            R.id.cbNose,
            R.id.cbShoes
    };

    private final int[] imageViewIds = {
            R.id.ivArms,
            R.id.ivEars,
            R.id.ivEyes,
            R.id.ivEyebrows,
            R.id.ivGlasses,
            R.id.ivHat,
            R.id.ivMouth,
            R.id.ivMustache,
            R.id.ivNose,
            R.id.ivShoes
    };

    // Penamaan tersendiri untuk tiap bagian tubuh pada Toast dan Log.d
    private final String[] partLabels = {
            "Arm",
            "Ear",
            "Eye",
            "Eyebrow",
            "Glasses",
            "Hat",
            "Mouth",
            "Mustache",
            "Nose",
            "Shoes"
    };

    private CheckBox[] partCheckBoxes;
    private ImageView[] partImageViews;

    // Flag untuk mencegah loop tak berujung saat sinkronisasi CheckBox master & bagian
    private boolean isUpdatingFromMaster = false;
    private boolean isUpdatingFromParts = false;
    private boolean isRestoringState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate dipanggil");

        // Pengambilan view utama dan status counter
        ImageView ivBody = findViewById(R.id.ivBody);
        if (ivBody != null) {
            ivBody.setVisibility(ImageView.VISIBLE);
        }

        cbSelectAll = findViewById(R.id.cbSelectAll);
        tvVisibleCount = findViewById(R.id.tvVisibleCount);

        int count = checkBoxIds.length;
        partCheckBoxes = new CheckBox[count];
        partImageViews = new ImageView[count];

        boolean[] restoredStates = null;
        if (savedInstanceState != null) {
            restoredStates = savedInstanceState.getBooleanArray(KEY_CHECKED_STATES);
        }

        isRestoringState = true;

        // Hubungkan tiap CheckBox dengan ImageView lalu pasang listener perubahannya
        for (int i = 0; i < count; i++) {
            partCheckBoxes[i] = findViewById(checkBoxIds[i]);
            partImageViews[i] = findViewById(imageViewIds[i]);

            final int index = i;
            boolean isChecked = (restoredStates != null && restoredStates.length == count)
                    ? restoredStates[i]
                    : (partCheckBoxes[i] != null && partCheckBoxes[i].isChecked());

            if (partCheckBoxes[i] != null) {
                partCheckBoxes[i].setChecked(isChecked);
            }
            applyPartVisibility(index, isChecked);

            if (partCheckBoxes[i] != null) {
                partCheckBoxes[i].setOnCheckedChangeListener((buttonView, checked) -> {
                    applyPartVisibility(index, checked);
                    if (!isRestoringState && !isUpdatingFromMaster) {
                        showPartFeedback(index, checked);
                        syncSelectAllState();
                    }
                    updateVisibleCounter();
                });
            }
        }

        // Listener CheckBox master dengan penamaan Toast khusus yang lebih natural
        if (cbSelectAll != null) {
            cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isRestoringState || isUpdatingFromParts) {
                    return;
                }
                isUpdatingFromMaster = true;
                for (int i = 0; i < partCheckBoxes.length; i++) {
                    if (partCheckBoxes[i] != null) {
                        partCheckBoxes[i].setChecked(isChecked);
                    }
                    applyPartVisibility(i, isChecked);
                }
                isUpdatingFromMaster = false;
                updateVisibleCounter();

                String pesanAll = getString(isChecked
                        ? R.string.toast_all_shown
                        : R.string.toast_all_hidden);
                showInstantToast(pesanAll);
                Log.d(TAG, "cbSelectAll -> " + (isChecked ? "ALL_CHECKED" : "ALL_UNCHECKED"));
            });
        }

        syncSelectAllState();
        updateVisibleCounter();
        isRestoringState = false;
    }

    /**
     - Menampilkan Toast terbaru dan membatalkan Toast sebelumnya agar tidak menumpuk.
     */
    private void showInstantToast(String message) {
        if (currentToast != null) {
            currentToast.cancel();
        }
        currentToast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
        currentToast.show();
    }

    /**
     - Mengubah visibilitas ImageView bagian tubuh antara VISIBLE dan INVISIBLE
     - agar posisi tata letak tetap konsisten.
     */
    private void applyPartVisibility(int index, boolean isVisible) {
        if (partImageViews[index] != null) {
            partImageViews[index].setVisibility(isVisible ? ImageView.VISIBLE : ImageView.INVISIBLE);
        }
    }

    /**
     - Menampilkan Toast dan menulis Log.d menggunakan nama khusus pada partLabels.
     */
    private void showPartFeedback(int index, boolean isChecked) {
        String label = (index >= 0 && index < partLabels.length)
                ? partLabels[index]
                : getString(R.string.part_fallback_label);
        int pesanResId = isChecked ? R.string.toast_part_shown : R.string.toast_part_hidden;
        showInstantToast(getString(pesanResId, label));
        Log.d(TAG, label + " -> " + (isChecked ? "VISIBLE" : "INVISIBLE"));
    }

    private void syncSelectAllState() {
        if (cbSelectAll == null) {
            return;
        }
        boolean allChecked = true;
        for (CheckBox cb : partCheckBoxes) {
            if (cb != null && !cb.isChecked()) {
                allChecked = false;
                break;
            }
        }
        isUpdatingFromParts = true;
        cbSelectAll.setChecked(allChecked);
        isUpdatingFromParts = false;
    }

    private void updateVisibleCounter() {
        if (tvVisibleCount == null) {
            return;
        }
        int visibleCount = 0;
        for (ImageView iv : partImageViews) {
            if (iv != null && iv.getVisibility() == ImageView.VISIBLE) {
                visibleCount++;
            }
        }
        tvVisibleCount.setText(getString(R.string.status_visible_format, visibleCount));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        boolean[] states = new boolean[partCheckBoxes.length];
        for (int i = 0; i < partCheckBoxes.length; i++) {
            states[i] = partCheckBoxes[i] != null && partCheckBoxes[i].isChecked();
        }
        outState.putBooleanArray(KEY_CHECKED_STATES, states);
    }

    // Log siklus hidup Activity untuk pemantauan di Logcat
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