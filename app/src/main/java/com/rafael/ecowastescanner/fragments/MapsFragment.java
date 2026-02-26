package com.rafael.ecowastescanner.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.HistoryDao;
import com.rafael.ecowastescanner.model.History;
import java.util.List;

public class MapsFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private HistoryDao historyDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_maps, container, false);
        historyDao = new HistoryDao(getContext());
        
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        
        return view;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Ambil semua data riwayat dari database
        List<History> historyList = historyDao.getAll();
        
        if (!historyList.isEmpty()) {
            LatLng lastLatLng = null;
            for (History h : historyList) {
                if (h.getLatitude() != 0 && h.getLongitude() != 0) {
                    LatLng pos = new LatLng(h.getLatitude(), h.getLongitude());
                    mMap.addMarker(new MarkerOptions()
                            .position(pos)
                            .title("Scan pada: " + h.getScanDate()));
                    lastLatLng = pos;
                }
            }
            
            // Fokuskan kamera ke lokasi scan terakhir
            if (lastLatLng != null) {
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastLatLng, 12f));
            }
        }
    }
}