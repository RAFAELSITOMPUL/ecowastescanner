package com.rafael.ecowastescanner.utils;

import android.app.Activity;
import com.journeyapps.barcodescanner.ScanOptions;
import com.journeyapps.barcodescanner.ScanContract;
import androidx.activity.result.ActivityResultLauncher;

public class QRScannerHelper {

    public static void startScanner(ActivityResultLauncher<ScanOptions> launcher) {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan a QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
        launcher.launch(options);
    }
}