package com.rafael.ecowastescanner.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.WasteDao;
import com.rafael.ecowastescanner.model.Waste;
import java.io.ByteArrayOutputStream;
import java.util.Random;

public class AddWasteActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private EditText etQrCode;
    private AutoCompleteTextView etName, actvCategory, actvWeight;
    private ImageView ivPhoto, ivGeneratedQr;
    private Button btnSave, btnTake;
    private ImageButton btnScanQr;
    private WasteDao wasteDao;
    private int wasteId = -1;
    private byte[] imageBytes = null;

    private final ActivityResultLauncher<ScanOptions> qrCodeLauncher = registerForActivityResult(new ScanContract(), result -> {
        if (result.getContents() != null) {
            String scannedCode = result.getContents();
            etQrCode.setText(scannedCode);
            updateQrPreview(scannedCode);
            Toast.makeText(this, "Berhasil scan: " + scannedCode, Toast.LENGTH_SHORT).show();
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_waste);

        etName = findViewById(R.id.etWasteName);
        actvCategory = findViewById(R.id.actvCategory);
        actvWeight = findViewById(R.id.actvWeight);
        etQrCode = findViewById(R.id.etWasteQrCode);
        ivPhoto = findViewById(R.id.ivWastePhoto);
        ivGeneratedQr = findViewById(R.id.ivGeneratedQr);
        btnTake = findViewById(R.id.btnTakePhoto);
        btnSave = findViewById(R.id.btnSaveWaste);
        btnScanQr = findViewById(R.id.btnScanQrInCrud);
        wasteDao = new WasteDao(this);

        setupDropdowns();

        btnScanQr.setOnClickListener(v -> startScanning());

        actvCategory.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCat = parent.getItemAtPosition(position).toString();
            generateAutoCode(selectedCat);
        });

        etQrCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateQrPreview(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (getIntent().hasExtra("waste_id")) {
            loadExistingData();
        }

        btnTake.setOnClickListener(v -> dispatchTakePictureIntent());
        btnSave.setOnClickListener(v -> saveWaste());
    }

    private void startScanning() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Arahkan kamera ke QR Code");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setCaptureActivity(ScanActivity.class);
        qrCodeLauncher.launch(options);
    }

    private void generateAutoCode(String category) {
        String prefix = "WS";
        switch (category) {
            case "Plastik": prefix = "PL"; break;
            case "Organik": prefix = "OR"; break;
            case "Kertas": prefix = "KP"; break;
            case "Logam": prefix = "LM"; break;
            case "Kaca": prefix = "KC"; break;
            case "Elektronik": prefix = "EL"; break;
        }
        int randomNum = new Random().nextInt(9000) + 1000;
        String autoCode = prefix + "-" + randomNum;
        etQrCode.setText(autoCode);
    }

    private void updateQrPreview(String text) {
        if (text != null && !text.isEmpty()) {
            try {
                MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
                BitMatrix bitMatrix = multiFormatWriter.encode(text, BarcodeFormat.QR_CODE, 300, 300);
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
                ivGeneratedQr.setImageBitmap(bitmap);
            } catch (WriterException e) {
                e.printStackTrace();
            }
        } else {
            ivGeneratedQr.setImageResource(R.drawable.ic_qr_code_sample);
        }
    }

    private void loadExistingData() {
        wasteId = getIntent().getIntExtra("waste_id", -1);
        etName.setText(getIntent().getStringExtra("waste_name"));
        actvCategory.setText(getIntent().getStringExtra("waste_category"), false);
        actvWeight.setText(String.valueOf(getIntent().getDoubleExtra("waste_weight", 0.0)), false);
        String qr = getIntent().getStringExtra("waste_qr");
        etQrCode.setText(qr);
        updateQrPreview(qr);
    }

    private void setupDropdowns() {
        // List Nama Sampah yang Lengkap
        String[] wasteNames = {
            "Botol Plastik", "Gelas Plastik", "Kantong Kresek", "Sedotan Plastik",
            "Sisa Sayuran", "Kulit Buah", "Nasi Sisa", "Daun Kering",
            "Kardus Bekas", "Kertas HVS", "Koran Lama", "Majalah",
            "Kaleng Soda", "Besi Tua", "Kawat Seng", "Tutup Botol Logam",
            "Botol Kaca", "Pecahan Piring", "Toples Kaca", "Cermin Rusak",
            "Baterai Bekas", "Lampu TL", "Kabel Rusak", "Charger HP"
        };
        ArrayAdapter<String> nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, wasteNames);
        etName.setAdapter(nameAdapter);

        String[] categories = {"Plastik", "Organik", "Kertas", "Logam", "Kaca", "Elektronik"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        actvCategory.setAdapter(catAdapter);

        String[] weights = {"0.1", "0.2", "0.5", "1.0", "1.5", "2.0", "5.0"};
        ArrayAdapter<String> weightAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, weights);
        actvWeight.setAdapter(weightAdapter);
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bitmap imageBitmap = (Bitmap) data.getExtras().get("data");
            ivPhoto.setImageBitmap(imageBitmap);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
            imageBytes = stream.toByteArray();
        }
    }

    private void saveWaste() {
        String name = etName.getText().toString().trim();
        String category = actvCategory.getText().toString().trim();
        String weightStr = actvWeight.getText().toString().trim();
        String qrCode = etQrCode.getText().toString().trim();

        if (name.isEmpty() || category.isEmpty() || weightStr.isEmpty() || qrCode.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            Waste waste = new Waste(name, category, weight, qrCode, imageBytes);
            if (wasteId != -1) {
                waste.setId(wasteId);
                wasteDao.update(waste);
            } else {
                wasteDao.insert(waste);
            }
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
        }
    }
}