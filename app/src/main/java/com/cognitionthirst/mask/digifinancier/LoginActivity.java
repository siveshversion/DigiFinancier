package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {
    private static final int RC_SIGN_IN = 9001;
    private EditText inputEmail, inputPassword;
    private FirebaseAuth auth;
    private ProgressBar progressBar;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_login);
            auth = FirebaseAuth.getInstance();

            if (auth.getCurrentUser() != null) {
                navigateToMain();
                return;
            }

            initViews();
            setupGoogleSignIn();
            setupClickListeners();
        } catch (Exception e) {
            android.util.Log.e("LoginActivity", "Error in onCreate", e);
            Toast.makeText(this, "App initialization error", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        inputEmail = findViewById(R.id.email);
        inputPassword = findViewById(R.id.password);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void setupClickListeners() {
        findViewById(R.id.btn_signup).setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
        findViewById(R.id.btn_reset_password).setOnClickListener(v -> startActivity(new Intent(this, ResetPasswordActivity.class)));
        findViewById(R.id.btn_login).setOnClickListener(v -> loginWithEmail());
        findViewById(R.id.btn_google_signin).setOnClickListener(v -> startActivityForResult(googleSignInClient.getSignInIntent(), RC_SIGN_IN));
    }

    private void loginWithEmail() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Enter email address!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter password!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                navigateToMain();
            } else {
                if (password.length() < 6) {
                    inputPassword.setError(getString(R.string.minimum_password));
                } else {
                    Toast.makeText(this, getString(R.string.auth_failed), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            try {
                String idToken = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException.class).getIdToken();
                auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) navigateToMain();
                        else Toast.makeText(this, "Authentication Failed", Toast.LENGTH_LONG).show();
                    });
            } catch (ApiException e) {
                android.util.Log.e("LoginActivity", "Google sign in failed: " + e.getStatusCode(), e);
                Toast.makeText(this, "Google sign-in failed: " + e.getStatusCode(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void navigateToMain() {
        startActivity(new Intent(this, DigiFinancier.class));
        finish();
    }
}
