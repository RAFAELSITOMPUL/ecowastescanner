package com.rafael.ecowastescanner.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.UserDao;
import com.rafael.ecowastescanner.model.User;
import com.rafael.ecowastescanner.utils.SessionManager;
import com.rafael.ecowastescanner.utils.SecurityUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvErrorMessage;
    private UserDao userDao;
    private SessionManager sessionManager;
    private LinearLayout llHeader, llForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        llHeader = findViewById(R.id.llHeader);
        llForm = findViewById(R.id.llForm);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        userDao = new UserDao(this);

        // Load and start animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        
        llHeader.startAnimation(fadeIn);
        llForm.startAnimation(slideUp);
        tvRegister.startAnimation(fadeIn);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showError("Email dan Password harus diisi!");
                return;
            }

            String hashedPw = SecurityUtils.hashPassword(password);
            User user = userDao.login(email, hashedPw);

            if (user != null) {
                tvErrorMessage.setVisibility(View.GONE);
                sessionManager.createLoginSession(user.getId(), user.getName(), user.getEmail());
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                showError("Email atau Password salah!");
            }
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
        // Add a simple shake animation for error
        Animation shake = AnimationUtils.loadAnimation(this, android.R.anim.fade_in); // placeholder or use custom shake
        tvErrorMessage.startAnimation(shake);
    }
}