package com.rafael.ecowastescanner.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.activities.AddWasteActivity;
import com.rafael.ecowastescanner.adapter.WasteAdapter;
import com.rafael.ecowastescanner.database.WasteDao;
import com.rafael.ecowastescanner.model.Waste;
import java.util.ArrayList;
import java.util.List;

public class WasteFragment extends Fragment {

    private RecyclerView rvWaste;
    private WasteAdapter adapter;
    private WasteDao wasteDao;
    private Button btnAdd;
    private SearchView searchView;
    private Spinner spinnerFilter;
    private List<Waste> allWasteList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_waste, container, false);
        
        rvWaste = view.findViewById(R.id.rvWaste);
        btnAdd = view.findViewById(R.id.btnAddWaste);
        searchView = view.findViewById(R.id.searchView);
        spinnerFilter = view.findViewById(R.id.spinnerCategoryFilter);
        wasteDao = new WasteDao(getContext());
        
        setupSpinner();
        
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddWasteActivity.class));
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterData(query, spinnerFilter.getSelectedItem().toString());
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterData(newText, spinnerFilter.getSelectedItem().toString());
                return false;
            }
        });

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterData(searchView.getQuery().toString(), parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        setupRecyclerView();
        return view;
    }

    private void setupSpinner() {
        String[] categories = {"Semua", "Plastik", "Organik", "Kertas", "Logam", "Kaca"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);
    }

    private void filterData(String query, String category) {
        List<Waste> filteredList = new ArrayList<>();
        for (Waste waste : allWasteList) {
            boolean matchesQuery = waste.getName().toLowerCase().contains(query.toLowerCase());
            boolean matchesCategory = category.equals("Semua") || waste.getCategory().equalsIgnoreCase(category);
            
            if (matchesQuery && matchesCategory) {
                filteredList.add(waste);
            }
        }
        adapter.updateList(filteredList);
    }

    @Override
    public void onResume() {
        super.onResume();
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        allWasteList = wasteDao.getAll();
        adapter = new WasteAdapter(allWasteList);
        rvWaste.setLayoutManager(new LinearLayoutManager(getContext()));
        rvWaste.setAdapter(adapter);
    }
}