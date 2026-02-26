package com.rafael.ecowastescanner.fragments;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.rafael.ecowastescanner.R;

public class DashboardFragment extends Fragment {

    private GridLayout glCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
        
        glCategories = view.findViewById(R.id.glCategories);
        
        setupSampleQRCodes(view);
        setupCategories(inflater);
        
        return view;
    }

    private void setupSampleQRCodes(View view) {
        // Setup individual sample QR items dengan QR Code yang digenerate otomatis
        setupQRItem(view.findViewById(R.id.qr_plastik), "PLASTIK", "PL-001", R.color.red_accent);
        setupQRItem(view.findViewById(R.id.qr_organik), "ORGANIK", "OR-002", R.color.green_primary);
        setupQRItem(view.findViewById(R.id.qr_kertas), "KERTAS", "KP-003", R.color.blue_accent);
        setupQRItem(view.findViewById(R.id.qr_logam), "LOGAM", "LM-004", R.color.orange_accent);
        setupQRItem(view.findViewById(R.id.qr_kaca), "KACA", "KC-005", R.color.purple_accent);
        setupQRItem(view.findViewById(R.id.qr_elektronik), "ELEKTRONIK", "EL-006", R.color.gray);
    }

    private void setupQRItem(View itemView, String category, String code, int colorRes) {
        if (itemView == null) return;
        TextView tvCat = itemView.findViewById(R.id.tvSampleCategory);
        TextView tvCode = itemView.findViewById(R.id.tvSampleCode);
        ImageView ivQR = itemView.findViewById(R.id.ivSampleQR); // Pastikan ID ini sesuai di XML
        
        tvCat.setText(category);
        tvCat.setBackgroundColor(ContextCompat.getColor(requireContext(), colorRes));
        if (tvCode != null) tvCode.setText("Kode: " + code);

        // Generate QR Code secara otomatis
        if (ivQR != null) {
            Bitmap qrBitmap = generateQRCode(code);
            if (qrBitmap != null) {
                ivQR.setImageBitmap(qrBitmap);
            }
        }
    }

    private Bitmap generateQRCode(String text) {
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(text, BarcodeFormat.QR_CODE, 300, 300);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            return barcodeEncoder.createBitmap(bitMatrix);
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void setupCategories(LayoutInflater inflater) {
        String[] catNames = {"Plastik", "Organik", "Kertas", "Logam", "Kaca", "Elektronik"};
        int[] catIcons = {R.drawable.ic_waste, R.drawable.ic_waste, R.drawable.ic_waste, R.drawable.ic_waste, R.drawable.ic_waste, R.drawable.ic_waste};
        
        glCategories.removeAllViews();
        for (int i = 0; i < catNames.length; i++) {
            View catView = inflater.inflate(R.layout.item_category_simple, glCategories, false);
            TextView tvName = catView.findViewById(R.id.tvCatName);
            ImageView ivIcon = catView.findViewById(R.id.ivCatIcon);
            
            tvName.setText(catNames[i]);
            ivIcon.setImageResource(catIcons[i]);
            
            glCategories.addView(catView);
        }
    }
}