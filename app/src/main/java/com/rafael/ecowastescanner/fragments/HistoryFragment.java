package com.rafael.ecowastescanner.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.adapter.HistoryAdapter;
import com.rafael.ecowastescanner.database.HistoryDao;
import java.util.List;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private HistoryDao historyDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        rvHistory = view.findViewById(R.id.rvHistory);
        historyDao = new HistoryDao(getContext());
        
        setupRecyclerView();
        
        return view;
    }

    private void setupRecyclerView() {
        List<Map<String, Object>> list = historyDao.getAllWithDetails();
        adapter = new HistoryAdapter(list);
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistory.setAdapter(adapter);
    }
}