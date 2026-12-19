package com.example.studentmanagement.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagement.R;
import com.example.studentmanagement.model.User;
import com.example.studentmanagement.service.AuthManager;

/** Local sign-in screen. It is the launcher entry point of the app. */
public class LoginActivity extends AppCompatActivity {

    private AuthManager auth;
    private EditText usernameInput;
    private EditText passwordInput;
    private TextView errorView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = AuthManager.getInstance(this);
        if (auth.isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);
        usernameInput = findViewById(R.id.login_username);
        passwordInput = findViewById(R.id.login_password);
        errorView = findViewById(R.id.login_error);

        findViewById(R.id.sign_in_button).setOnClickListener(v -> attemptLogin());
        passwordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private void attemptLogin() {
        try {
            User user = auth.login(
                    usernameInput.getText().toString(),
                    passwordInput.getText().toString());
            Toast.makeText(this, getString(R.string.signed_in_as, user.getDisplayName()),
                    Toast.LENGTH_SHORT).show();
            openMain();
        } catch (IllegalArgumentException e) {
            errorView.setText(e.getMessage());
            errorView.setVisibility(View.VISIBLE);
            passwordInput.setText("");
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
