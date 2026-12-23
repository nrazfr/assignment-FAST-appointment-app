package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import com.example.enhancementmodule.databinding.ActivitySignInBinding;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class SignInActivity extends AppCompatActivity {

    private ActivitySignInBinding binding;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferenceManager = new PreferenceManager(getApplicationContext());

        // Fix the syntax error in the condition
        if (preferenceManager.getBoolean(Constants.KEY_IS_SIGNED_IN) &&
                Constants.USER_TYPE_STUDENT.equals(preferenceManager.getString(Constants.KEY_ROLE))) {
            Intent intent = new Intent(getApplicationContext(), MainMenuActivity.class);
            startActivity(intent);
        }
        else if (preferenceManager.getBoolean(Constants.KEY_IS_SIGNED_IN) &&
                Constants.USER_TYPE_LECTURER.equals(preferenceManager.getString(Constants.KEY_ROLE))) {
            Intent intent = new Intent(getApplicationContext(), LecturerMenuActivity.class);
            startActivity(intent);

        }

        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setListeners();
    }

    private void setListeners(){
        binding.textCreateNewAccount.setOnClickListener(V ->
                startActivity(new Intent(getApplicationContext(),SignUpActivity.class)));
        binding.buttonSignIn.setOnClickListener(v -> {
            if(isValidSignIn()){
                signIn();
            }
        });

    }

    private void signIn() {

        loading(true);
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        String email = binding.inputEmail.getText().toString();
        String password = binding.inputPassword.getText().toString();

        database.collection(Constants.KEY_COLLECTION_USERS)
                .whereEqualTo(Constants.KEY_EMAIL, email)
                .whereEqualTo(Constants.KEY_PASSWORD, password)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null
                            && task.getResult().getDocuments().size() > 0) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);

                        // Retrieving user role from Firestore
                        String userRole = documentSnapshot.getString(Constants.KEY_ROLE);

                        // Ensure that userRole is not null
                        if (userRole != null) {
                            preferenceManager.putBoolean(Constants.KEY_IS_SIGNED_IN, true);
                            preferenceManager.putString(Constants.KEY_USER_ID, documentSnapshot.getId());
                            preferenceManager.putString(Constants.KEY_NAME, documentSnapshot.getString(Constants.KEY_NAME));
                            preferenceManager.putString(Constants.KEY_EMAIL, documentSnapshot.getString(Constants.KEY_EMAIL));
                            preferenceManager.putString(Constants.KEY_IMAGE, documentSnapshot.getString(Constants.KEY_IMAGE));
                            preferenceManager.putString(Constants.KEY_ROLE, userRole);

                            Intent intent;
                            if (Constants.USER_TYPE_STUDENT.equals(userRole)) {
                                intent = new Intent(getApplicationContext(), MainMenuActivity.class);
                            } else  {
                                intent = new Intent(getApplicationContext(), LecturerMenuActivity.class);
                            }


                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);


                        } else {
                            loading(false);
                            showToast("User role not specified. Please contact support.");
                        }
                    } else {
                        loading(false);
                        showToast("Unable to sign in. Please try again.");
                    }
                });

    }

    private void loading(Boolean isLoading) {
        if (isLoading) {
            binding.buttonSignIn.setVisibility(View.INVISIBLE);
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.progressBar.setVisibility(View.INVISIBLE);
            binding.buttonSignIn.setVisibility(View.VISIBLE);

        }
    }


    private void showToast(String message) {
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }

    private Boolean isValidSignIn() {

        if  (binding.inputEmail.getText().toString().trim().isEmpty()) {
            showToast("Please enter your email.");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(binding.inputEmail.getText().toString()).matches()) {
            showToast("Please enter a valid email.");
            return false;
        } else if (binding.inputPassword.getText().toString().trim().isEmpty()) {
            showToast("Please enter a password.");
            return false;
        }  else {
            return true;
        }
    }



}