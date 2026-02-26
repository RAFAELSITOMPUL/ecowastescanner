package com.rafael.ecowastescanner.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.util.ArrayList;
import java.util.List;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.activities.AddWasteActivity;
import com.rafael.ecowastescanner.database.WasteDao;
import com.rafael.ecowastescanner.model.Waste;

public class WasteAdapter extends RecyclerView.Adapter<WasteAdapter.ViewHolder> {

    private List<Waste> wasteList;
    private WasteDao wasteDao;

    public WasteAdapter(List<Waste> wasteList) {
        this.wasteList = wasteList;
    }

    public void updateList(List<Waste> newList) {
        this.wasteList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, category, weight, qrValue;
        ImageView ivQrCode, ivWastePhoto, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvName);
            category = itemView.findViewById(R.id.tvCategory);
            weight = itemView.findViewById(R.id.tvWeight);
            qrValue = itemView.findViewById(R.id.tvQrValue);
            ivQrCode = itemView.findViewById(R.id.ivQrCode);
            ivWastePhoto = itemView.findViewById(R.id.ivWastePhotoItem);
            // Asumsi ada tombol delete di item_waste.xml, jika tidak kita pakai long click
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waste, parent, false);
        wasteDao = new WasteDao(parent.getContext());
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Waste waste = wasteList.get(position);
        holder.name.setText(waste.getName());
        holder.category.setText(waste.getCategory());
        holder.weight.setText(waste.getWeight() + " kg");
        holder.qrValue.setText("QR: " + waste.getQrCode());

        if (waste.getImage() != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(waste.getImage(), 0, waste.getImage().length);
            holder.ivWastePhoto.setImageBitmap(bitmap);
            holder.ivWastePhoto.setVisibility(View.VISIBLE);
        } else {
            holder.ivWastePhoto.setVisibility(View.GONE);
        }

        if (waste.getQrCode() != null && !waste.getQrCode().isEmpty()) {
            try {
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                Bitmap bitmap = barcodeEncoder.encodeBitmap(waste.getQrCode(), BarcodeFormat.QR_CODE, 200, 200);
                holder.ivQrCode.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Edit on Click
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, AddWasteActivity.class);
            intent.putExtra("waste_id", waste.getId());
            intent.putExtra("waste_name", waste.getName());
            intent.putExtra("waste_category", waste.getCategory());
            intent.putExtra("waste_weight", waste.getWeight());
            intent.putExtra("waste_qr", waste.getQrCode());
            context.startActivity(intent);
        });

        // Delete on Long Click dengan Konfirmasi
        holder.itemView.setOnLongClickListener(v -> {
            showDeleteDialog(v.getContext(), waste, position);
            return true;
        });
    }

    private void showDeleteDialog(Context context, Waste waste, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Hapus Data")
                .setMessage("Apakah Anda yakin ingin menghapus data '" + waste.getName() + "'?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    if (wasteDao.delete(waste.getId())) {
                        wasteList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, wasteList.size());
                        Toast.makeText(context, "Data dihapus", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return wasteList.size();
    }
}