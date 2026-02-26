package com.rafael.ecowastescanner;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.rafael.ecowastescanner.activities.LoginActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Redirect to LoginActivity in activities package
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}