package com.example.stipathfinder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.microsoft.identity.client.AuthenticationCallback;
import com.microsoft.identity.client.IAuthenticationResult;
import com.microsoft.identity.client.IAccount;
import com.microsoft.identity.client.ISingleAccountPublicClientApplication;
import com.microsoft.identity.client.PublicClientApplication;
import com.microsoft.identity.client.exception.MsalException;

public class LoginActivity extends AppCompatActivity {

    private ISingleAccountPublicClientApplication msalApp;
    private ProgressBar progressBar;
    private Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        progressBar = findViewById(R.id.progressBar);
        loginBtn = findViewById(R.id.loginButton);

        // Initially hide login button and show progress bar
        loginBtn.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        // Initialize MSAL
        PublicClientApplication.createSingleAccountPublicClientApplication(
                this,
                R.raw.auth_config,
                new PublicClientApplication.ISingleAccountApplicationCreatedListener() {
                    @Override
                    public void onCreated(ISingleAccountPublicClientApplication application) {
                        msalApp = application;

                        // Check if user is already signed in
                        msalApp.getCurrentAccountAsync(new ISingleAccountPublicClientApplication.CurrentAccountCallback() {
                            @Override
                            public void onAccountLoaded(IAccount activeAccount) {
                                progressBar.setVisibility(View.GONE);
                                if (activeAccount != null) {
                                    // Already signed in → show email
                                    String email = activeAccount.getUsername();
                                    Toast.makeText(LoginActivity.this,
                                            "Already logged in as: " + email,
                                            Toast.LENGTH_LONG).show();

                                    // Navigate to MainActivity
                                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                    finish();
                                } else {
                                    // Not logged in → show login button
                                    loginBtn.setVisibility(View.VISIBLE);
                                }
                            }

                            @Override
                            public void onAccountChanged(IAccount priorAccount, IAccount currentAccount) {
                                // Not needed
                            }

                            @Override
                            public void onError(MsalException exception) {
                                progressBar.setVisibility(View.GONE);
                                loginBtn.setVisibility(View.VISIBLE);
                                Toast.makeText(LoginActivity.this,
                                        "Failed to check account: " + exception.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    }

                    @Override
                    public void onError(MsalException exception) {
                        progressBar.setVisibility(View.GONE);
                        loginBtn.setVisibility(View.VISIBLE);
                        Toast.makeText(LoginActivity.this,
                                "MSAL init failed: " + exception.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                }
        );

        // Login button click listener
        loginBtn.setOnClickListener(v -> {
            if (msalApp == null) return;

            msalApp.signIn(
                    LoginActivity.this,
                    null,
                    new String[]{"User.Read"},
                    new AuthenticationCallback() {
                        @Override
                        public void onSuccess(IAuthenticationResult result) {
                            Toast.makeText(LoginActivity.this,
                                    "Logged in: " + result.getAccount().getUsername(),
                                    Toast.LENGTH_LONG).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        }

                        @Override
                        public void onError(MsalException exception) {
                            Toast.makeText(LoginActivity.this,
                                    "Login failed: " + exception.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onCancel() {
                            Toast.makeText(LoginActivity.this,
                                    "Login canceled",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });
    }
}
