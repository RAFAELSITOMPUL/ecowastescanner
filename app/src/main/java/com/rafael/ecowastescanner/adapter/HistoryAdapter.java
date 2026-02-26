package com.rafael.ecowastescanner.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import com.rafael.ecowastescanner.R;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<Map<String, Object>> historyList;

    public HistoryAdapter(List<Map<String, Object>> historyList) {
        this.historyList = historyList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvDate, tvPoints;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWasteName);
            tvCategory = itemView.findViewById(R.id.tvWasteCategory);
            tvDate = itemView.findViewById(R.id.tvScanDate);
            tvPoints = itemView.findViewById(R.id.tvPointAward);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Map<String, Object> data = historyList.get(position);
        
        holder.tvName.setText(String.valueOf(data.get("waste_name")));
        holder.tvCategory.setText("Kategori: " + data.get("category"));
        holder.tvDate.setText(String.valueOf(data.get("date")));
        holder.tvPoints.setText("+10 Poin");
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }
    
    public void updateList(List<Map<String, Object>> newList) {
        this.historyList = newList;
        notifyDataSetChanged();
    }
}