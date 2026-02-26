package com.rafael.ecowastescanner.activities;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.rafael.ecowastescanner.R;
import com.rafael.ecowastescanner.database.UserDao;
import com.rafael.ecowastescanner.model.User;
import com.rafael.ecowastescanner.utils.SecurityUtils;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button btnRegister;
    private TextView tvLogin, tvErrorMessage;
    private UserDao userDao;
    private LinearLayout llRegHeader, llRegForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        llRegHeader = findViewById(R.id.llRegHeader);
        llRegForm = findViewById(R.id.llRegForm);
        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        tvErrorMessage = findViewById(R.id.tvRegErrorMessage);
        userDao = new UserDao(this);

        // Load and start animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        
        llRegHeader.startAnimation(fadeIn);
        llRegForm.startAnimation(slideUp);
        tvLogin.startAnimation(fadeIn);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("Semua field harus diisi!");
                return;
            }

            if (!SecurityUtils.isValidEmail(email)) {
                showError("Format email tidak valid!");
                return;
            }

            if (password.length() < 6) {
                showError("Password minimal 6 karakter!");
                return;
            }

            // Hash password sebelum disimpan
            String hashedPw = SecurityUtils.hashPassword(password);
            long id = userDao.register(new User(name, email, hashedPw));
            
            if (id > 0) {
                tvErrorMessage.setVisibility(View.GONE);
                Toast.makeText(this, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                showError("Registrasi Gagal! Email mungkin sudah terdaftar.");
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
        Animation shake = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        tvErrorMessage.startAnimation(shake);
    }
}