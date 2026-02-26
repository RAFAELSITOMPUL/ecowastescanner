package com.rafael.ecowastescanner.fragments;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.WasteDao;
import com.rafael.ecowastescanner.model.Waste;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsFragment extends Fragment {

    private PieChart pieChart;
    private WasteDao wasteDao;
    private Button btnExportPdf;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);
        pieChart = view.findViewById(R.id.pieChart);
        btnExportPdf = view.findViewById(R.id.btnExportPdf);
        wasteDao = new WasteDao(getContext());

        setupPieChart();

        btnExportPdf.setOnClickListener(v -> exportToPdf());

        return view;
    }

    private void setupPieChart() {
        List<Waste> list = wasteDao.getAll();
        Map<String, Double> categoryMap = new HashMap<>();

        for (Waste w : list) {
            String cat = w.getCategory();
            categoryMap.put(cat, categoryMap.getOrDefault(cat, 0.0) + w.getWeight());
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Waste Categories");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(16f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Waste Distribution");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void exportToPdf() {
        List<Waste> list = wasteDao.getAll();
        if (list.isEmpty()) {
            Toast.makeText(getContext(), "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalWeight = 0;
        Map<String, Double> categoryMap = new HashMap<>();
        for (Waste w : list) {
            totalWeight += w.getWeight();
            String cat = w.getCategory();
            categoryMap.put(cat, categoryMap.getOrDefault(cat, 0.0) + w.getWeight());
        }

        String topCategory = "";
        double maxWeight = -1;
        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            if (entry.getValue() > maxWeight) {
                maxWeight = entry.getValue();
                topCategory = entry.getKey();
            }
        }

        try {
            File pdfFile = new File(getContext().getExternalFilesDir(null), "WasteReport.pdf");
            PdfWriter writer = new PdfWriter(new FileOutputStream(pdfFile));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("EcoWaste Scanner Report").setFontSize(20).setBold());
            document.add(new Paragraph("Total Waste Weight: " + totalWeight + " kg"));
            document.add(new Paragraph("Most Common Category: " + topCategory));
            document.add(new Paragraph("\n"));

            // Capture PieChart as Bitmap
            Bitmap bitmap = pieChart.getChartBitmap();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            ImageData imageData = ImageDataFactory.create(byteArray);
            Image image = new Image(imageData);
            image.setWidth(500f);

            document.add(new Paragraph("Waste Statistics Chart:"));
            document.add(image);

            document.close();
            Toast.makeText(getContext(), "PDF Exported to: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error exporting PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}