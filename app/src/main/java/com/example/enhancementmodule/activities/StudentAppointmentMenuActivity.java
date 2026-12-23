package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

public class StudentAppointmentMenuActivity extends AppCompatActivity {

    TextView textName;
    ImageView imageProfile;  // Replace with your actual image view ID
    CardView cardBookingAppt;
    CardView cardRequestAppt;
    CardView cardUpcoming;
    CardView cardManageSlots;
    CardView cardMainMenu;
    CardView cardStatus;
    //CardView cardLogout;

    private PreferenceManager preferenceManager;

    private void initViews() {
        setContentView(R.layout.activity_student_appointment_menu);
        cardBookingAppt = findViewById(R.id.cardBookingAppointment);
        cardRequestAppt = findViewById(R.id.requestAppointment);
        cardUpcoming = findViewById(R.id.cardAppointment);
        cardMainMenu = findViewById(R.id.cardMainMenu);
        cardStatus = findViewById(R.id.cardRequestStatus);
        //cardLogout = findViewById(R.id.cardLogout);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        preferenceManager = new PreferenceManager(getApplicationContext());
        initViews();
        loadUserDetails();
        getToken();

        super.onCreate(savedInstanceState);


        cardBookingAppt.setOnClickListener(v -> {
            Intent intent = new Intent(StudentAppointmentMenuActivity.this, SearchLecturerActivity.class);
            startActivity(intent);
            //showToast("Profile Clicked");
        });
        cardRequestAppt.setOnClickListener(v -> {
            //showToast("Chat Clicked");
            Intent intent = new Intent(StudentAppointmentMenuActivity.this, requestAppointment.class);
            startActivity(intent);
            preferenceManager = new PreferenceManager(getApplicationContext());
        });
        cardUpcoming.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //showToast("Appointment Clicked");
                Intent intent = new Intent(StudentAppointmentMenuActivity.this, AppointmentsActivity.class);
                startActivity(intent);
                preferenceManager = new PreferenceManager(getApplicationContext());
            }
        });

        cardMainMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentAppointmentMenuActivity.this, MainMenuActivity.class);
                startActivity(intent);
                //showToast("Notification Clicked");
            }
        });

        cardStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(StudentAppointmentMenuActivity.this, studentStatus.class);
                startActivity(intent);
                preferenceManager = new PreferenceManager(getApplicationContext());
            }
        });
        //cardLogout.setOnClickListener(new View.OnClickListener() {
        //@Override
        //public void onClick(View v) {
        //signOut();
        //Intent intent = new Intent(MainMenuActivity.this, SignInActivity.class);
        //startActivity(intent);
        //showToast("Logout Clicked");

        //}
        //});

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
}