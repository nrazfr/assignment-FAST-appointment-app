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

public class LecturerAppointmentMenuActivity extends AppCompatActivity {

    TextView textName;
    ImageView imageProfile;  // Replace with your actual image view ID
    CardView cardSchedule;
    CardView cardRequestList;
    CardView cardUpcoming;
    CardView cardManageSlots;
    CardView cardMainMenu;
    //CardView cardLogout;

    private PreferenceManager preferenceManager;

    private void initViews() {
        setContentView(R.layout.activity_lecturer_appointment_menu);
        cardSchedule = findViewById(R.id.cardScheduleAppointment);
        cardRequestList = findViewById(R.id.requestList);
        cardUpcoming = findViewById(R.id.cardAppointment);
        cardManageSlots = findViewById(R.id.cardManageSlots);
        cardMainMenu = findViewById(R.id.cardMainMenu);
        //cardLogout = findViewById(R.id.cardLogout);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        preferenceManager = new PreferenceManager(getApplicationContext());
        initViews();
        loadUserDetails();
        getToken();

        super.onCreate(savedInstanceState);


        cardSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(LecturerAppointmentMenuActivity.this, Test_post_appointment.class);
            startActivity(intent);
            //showToast("Profile Clicked");
        });
        cardRequestList.setOnClickListener(v -> {
            //showToast("Chat Clicked");
            Intent intent = new Intent(LecturerAppointmentMenuActivity.this, LecturerRequestAppointmentActivity.class);
            startActivity(intent);
            preferenceManager = new PreferenceManager(getApplicationContext());
        });
        cardUpcoming.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Appointment Clicked");
                Intent intent = new Intent(LecturerAppointmentMenuActivity.this, AppointmentsActivity.class);
                startActivity(intent);
            }
        });
        cardManageSlots.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LecturerAppointmentMenuActivity.this, LectureManageSlot.class);
                startActivity(intent);
            }
        });
        cardMainMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LecturerAppointmentMenuActivity.this, LecturerMenuActivity.class);
                startActivity(intent);
                //showToast("Notification Clicked");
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