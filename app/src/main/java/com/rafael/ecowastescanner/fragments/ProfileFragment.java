package com.rafael.ecowastescanner.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.activities.LoginActivity;
import com.rafael.ecowastescanner.database.UserDao;
import com.rafael.ecowastescanner.model.User;
import com.rafael.ecowastescanner.utils.SessionManager;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvPoints, tvBadge;
    private Button btnLogout;
    private SessionManager sessionManager;
    private UserDao userDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        sessionManager = new SessionManager(getContext());
        userDao = new UserDao(getContext());
        
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvPoints = view.findViewById(R.id.tvUserPoints);
        tvBadge = view.findViewById(R.id.tvUserBadge);
        btnLogout = view.findViewById(R.id.btnLogout);
        
        loadUserData();
        
        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        
        return view;
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        if (userId != -1) {
            User user = userDao.getUserById(userId);
            if (user != null) {
                tvName.setText(user.getName());
                tvEmail.setText(user.getEmail());
                tvPoints.setText(String.valueOf(user.getPoints()));
                tvBadge.setText(user.getBadge());
            }
        }
    }
}