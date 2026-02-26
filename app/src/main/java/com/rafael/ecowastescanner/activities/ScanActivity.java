package com.rafael.ecowastescanner.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.client.android.BeepManager;
import com.journeyapps.barcodescanner.CaptureManager;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.HistoryDao;
import com.rafael.ecowastescanner.model.History;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScanActivity extends AppCompatActivity {

    private CaptureManager capture;
    private DecoratedBarcodeView barcodeScannerView;
    private HistoryDao historyDao;
    private BeepManager beepManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        barcodeScannerView = findViewById(R.id.barcode_scanner);
        historyDao = new HistoryDao(this);
        
        // Inisialisasi BeepManager untuk suara dan getaran
        beepManager = new BeepManager(this);
        beepManager.setBeepEnabled(true);
        beepManager.setVibrateEnabled(true);

        capture = new CaptureManager(this, barcodeScannerView);
        capture.initializeFromIntent(getIntent(), savedInstanceState);
        capture.setShowMissingCameraPermissionDialog(false);
        
        barcodeScannerView.decodeContinuous(result -> {
            // Mainkan suara beep dan getar
            beepManager.playBeepSoundAndVibrate();
            
            String qrCode = result.getText();
            saveScanHistory(qrCode);
            
            // Tampilkan pesan singkat
            runOnUiThread(() -> {
                Toast.makeText(this, "Berhasil di-scan!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void saveScanHistory(String qrCode) {
        try {
            // Logika simpan history (jika ID numerik atau string)
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            // Karena waste_id di database int, kita coba parse atau gunakan ID default
            int idToSave = 0;
            try {
                idToSave = Integer.parseInt(qrCode);
            } catch (Exception e) {
                // Jika bukan angka, bisa dicari ID-nya di database waste berdasarkan qr_code string
                // Untuk sementara kita gunakan 0 atau logika lain
            }
            historyDao.insert(new History(idToSave, currentDate));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        capture.onSaveInstanceState(outState);
    }
}
