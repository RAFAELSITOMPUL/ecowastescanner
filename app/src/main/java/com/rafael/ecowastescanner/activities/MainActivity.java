package com.rafael.ecowastescanner.activities;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.fragments.DashboardFragment;
import com.rafael.ecowastescanner.fragments.HistoryFragment;
import com.rafael.ecowastescanner.fragments.ProfileFragment;
import com.rafael.ecowastescanner.fragments.ScanFragment;
import com.rafael.ecowastescanner.fragments.WasteFragment;
import com.rafael.ecowastescanner.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.scheduleDailyReminder(this);

        bottomNav = findViewById(R.id.bottom_navigation);
        
        // Animasi muncul untuk Navbar
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        bottomNav.startAnimation(slideUp);
        
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                selectedFragment = new DashboardFragment();
            } else if (id == R.id.nav_scan) {
                selectedFragment = new ScanFragment();
            } else if (id == R.id.nav_waste) {
                selectedFragment = new WasteFragment();
            } else if (id == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}