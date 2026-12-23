package com.example.enhancementmodule.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;


public class LecturerMenuActivity extends AppCompatActivity {

    TextView textName;
    ImageView imageProfile;  // Replace with your actual image view ID
    CardView cardProfile;
    CardView cardChat;
    CardView cardAppointment;
    CardView cardMyCalendar;
    CardView cardNotification;
    CardView cardLogout;

    private PreferenceManager preferenceManager;

    private void initViews() {
        setContentView(R.layout.activity_lecturer_menu);
        cardProfile = findViewById(R.id.cardProfile);
        cardChat = findViewById(R.id.cardChat);
        cardAppointment = findViewById(R.id.cardAppointment);
        cardMyCalendar = findViewById(R.id.cardMyCalendar);
        cardNotification = findViewById(R.id.cardNotification);
        cardLogout = findViewById(R.id.cardLogout);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        preferenceManager = new PreferenceManager(getApplicationContext());
        initViews();
        loadUserDetails();
        getToken();

        super.onCreate(savedInstanceState);


        cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(LecturerMenuActivity.this, ProfileActivity.class);
            startActivity(intent);
            //showToast("Profile Clicked");
        });
        cardChat.setOnClickListener(v -> {
            //showToast("Chat Clicked");
            Intent intent = new Intent(LecturerMenuActivity.this, RecentChatActivity.class);
            startActivity(intent);
            preferenceManager = new PreferenceManager(getApplicationContext());
        });
        cardAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Appointment Clicked");
                Intent intent = new Intent(LecturerMenuActivity.this, LecturerAppointmentMenuActivity.class);
                startActivity(intent);
                preferenceManager = new PreferenceManager(getApplicationContext());
            }
        });
        cardMyCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Intent intent = new Intent(MainActivity.this, MyCalendar.class);
                //startActivity(intent);
                //showToast("My Calendar Clicked");
            }
        });
        cardNotification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Intent intent = new Intent(MainActivity.this, Notification.class);
                //startActivity(intent);
                showToast("Notification Clicked");
            }
        });
        cardLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signOut();
                //Intent intent = new Intent(MainMenuActivity.this, SignInActivity.class);
                //startActivity(intent);
                //showToast("Logout Clicked");

            }
        });

    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void getToken(){
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(this::updateToken);
    }

    private void updateToken(String token) {
        FirebaseFirestore database = FirebaseFirestore.getInstance();

        DocumentReference documentReference =
                database.collection(Constants.KEY_COLLECTION_USERS).document(
                        preferenceManager.getString(Constants.KEY_USER_ID)
                );
        documentReference.update(Constants.KEY_FCM_TOKEN, token)
                //.addOnSuccessListener(unused -> showToast("Token updated successfully"))
                .addOnFailureListener(e -> showToast("Unable to update token"));
    }

    private void loadUserDetails() {

        imageProfile = findViewById(R.id.imageProfile);
        textName = findViewById(R.id.nameTV);
        textName.setText(preferenceManager.getString(Constants.KEY_NAME));
        byte[] bytes = Base64.decode(preferenceManager.getString(Constants.KEY_IMAGE), Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        imageProfile.setImageBitmap(bitmap);
    }

    private void signOut() {
        showToast("Signing out...");
        FirebaseFirestore database = FirebaseFirestore.getInstance();

        DocumentReference documentReference =
                database.collection(Constants.KEY_COLLECTION_USERS).document(
                        preferenceManager.getString(Constants.KEY_USER_ID)
                );
        HashMap<String, Object> updates = new HashMap<>();
        updates.put(Constants.KEY_FCM_TOKEN, FieldValue.delete());
        documentReference.update(updates)
                .addOnSuccessListener(unused -> {
                    preferenceManager.clear();
                    startActivity(new Intent(getApplicationContext(), SignInActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> showToast("Unable to sign out"));
    }
}
