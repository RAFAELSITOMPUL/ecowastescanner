package com.rafael.ecowastescanner.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.activities.ScanActivity;
import com.rafael.ecowastescanner.database.HistoryDao;
import com.rafael.ecowastescanner.database.UserDao;
import com.rafael.ecowastescanner.database.WasteDao;
import com.rafael.ecowastescanner.model.History;
import com.rafael.ecowastescanner.model.User;
import com.rafael.ecowastescanner.model.Waste;
import com.rafael.ecowastescanner.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class ScanFragment extends Fragment {

    private FusedLocationProviderClient fusedLocationClient;
    private SessionManager sessionManager;
    private UserDao userDao;

    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean cameraGranted = result.getOrDefault(Manifest.permission.CAMERA, false);
                if (cameraGranted != null && cameraGranted) {
                    startQRScanner();
                } else {
                    Toast.makeText(getContext(), "Izin kamera dibutuhkan untuk scan", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<ScanOptions> qrCodeLauncher = registerForActivityResult(new ScanContract(), result -> {
        if (result.getContents() != null) {
            String qrCode = result.getContents();
            getLocationAndSave(qrCode);
        }
    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scan, container, false);
        Button btnStartScan = view.findViewById(R.id.btnStartScan);
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        sessionManager = new SessionManager(requireContext());
        userDao = new UserDao(requireContext());
        
        btnStartScan.setOnClickListener(v -> checkPermissions());
        
        return view;
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startQRScanner();
        } else {
            requestPermissionLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void startQRScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Arahkan kamera ke QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setCaptureActivity(ScanActivity.class);
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        qrCodeLauncher.launch(options);
    }

    private void getLocationAndSave(String qrCode) {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
                double lat = 0, lon = 0;
                if (location != null) {
                    lat = location.getLatitude();
                    lon = location.getLongitude();
                }
                saveScanData(qrCode, lat, lon);
            });
        } else {
            saveScanData(qrCode, 0, 0);
        }
    }

    private void saveScanData(String qrCode, double lat, double lon) {
        WasteDao wasteDao = new WasteDao(requireContext());
        HistoryDao historyDao = new HistoryDao(requireContext());
        
        long wasteId = wasteDao.insert(new Waste("Produk Scan (" + qrCode + ")", "Umum", 0.5, qrCode));
        
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        historyDao.insert(new History((int)wasteId, date, lat, lon));

        updateUserPoints();

        Toast.makeText(requireContext(), "Scan Berhasil: " + qrCode + "\n+10 Poin", Toast.LENGTH_LONG).show();
    }

    private void updateUserPoints() {
        int userId = sessionManager.getUserId();
        if (userId != -1) {
            User user = userDao.getUserById(userId);
            if (user != null) {
                int currentPoints = user.getPoints() + 10;
                String badge = user.getBadge();
                if (currentPoints >= 100 && !"Eco Hero".equals(badge)) {
                    badge = "Eco Hero";
                    Toast.makeText(getContext(), "Selamat! Kamu mendapatkan badge Eco Hero!", Toast.LENGTH_LONG).show();
                }
                userDao.updatePoints(userId, currentPoints, badge);
            }
        }
    }
}