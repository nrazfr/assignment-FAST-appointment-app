package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class Test_post_appointment extends AppCompatActivity {

    private PreferenceManager preferenceManager;
    List<AppointmentData> dataList = new ArrayList<>();
    EditText lecture;
    Spinner time;
    Button btAdd, btList;
    ArrayAdapter<String> timeSlotAdapter;
    private FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_test_post_appointment);

        preferenceManager = new PreferenceManager(getApplicationContext());
        lecture = findViewById(R.id.lecName_stuts);
        lecture.setText(preferenceManager.getString(Constants.KEY_NAME));

        db = FirebaseFirestore.getInstance();
        time = findViewById(R.id.timeSlotSpinner);
        btAdd = findViewById(R.id.btn_create);
        btList = findViewById(R.id.btn_list);

        //String[] teachers = {"Dr. Hafiza", "Dr. Faizan", "Prof. Ts. Dr. Zaman"};
        List<String> timeSlots = new ArrayList<>();
        timeSlots.add("select time");

        //ArrayAdapter<String> teacherAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, teachers);
        timeSlotAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeSlots);

        //teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeSlotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        time.setAdapter(timeSlotAdapter);

        time.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_UP){
                    // Create a new instance of DatePickerDialog and show it
                    Calendar calendar = Calendar.getInstance();
                    int year = calendar.get(Calendar.YEAR);
                    int month = calendar.get(Calendar.MONTH);
                    int day = calendar.get(Calendar.DAY_OF_MONTH);
                    DatePickerDialog datePickerDialog = new DatePickerDialog(Test_post_appointment.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            // After the user has selected the date, show the TimePickerDialog
                            int hour = calendar.get(Calendar.HOUR_OF_DAY);
                            int minute = calendar.get(Calendar.MINUTE);
                            TimePickerDialog timePickerDialog = new TimePickerDialog(Test_post_appointment.this, new TimePickerDialog.OnTimeSetListener() {
                                @Override
                                public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                                    // Do something with the time chosen by the user
                                    String dateTime = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", dayOfMonth) + " " + String.format("%02d", hourOfDay) + ":" + String.format("%02d", minute);

                                    // Update the spinner
                                    timeSlots.clear();
                                    timeSlots.add(dateTime);
                                    timeSlotAdapter.notifyDataSetChanged();
                                }
                            }, hour, minute, false);
                            timePickerDialog.show();
                        }
                    }, year, month, day);
                    datePickerDialog.show();
                }
                return false;
            }
        });

        btAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //get string from spinner
                String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);
                String lectureName = preferenceManager.getString(Constants.KEY_NAME);
                String timeslot = time.getSelectedItem().toString();

                if(!lectureName.equals("") && !timeslot.equals("") && !timeslot.equals("select time")){
                    AppointmentData data = new AppointmentData();
                    //set text on data
                    data.setLecturerName(lectureName);
                    data.setTime(timeslot);
                    data.setAvailable(1);
                    data.setLecturerId(lecturerId);
                    //Insert text in database
                    db.collection("Request_appointments")
                            .add(data)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    Toast.makeText(Test_post_appointment.this, "Successful", Toast.LENGTH_SHORT).show();
                                    String newDocumentId = documentReference.getId();
                                    documentReference.update("documentId", newDocumentId);
                                    Intent intent = new Intent(Test_post_appointment.this, AppointmentsActivity.class);
                                    startActivity(intent);
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(Test_post_appointment.this, "Error writing to Firestore", Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    Toast.makeText(Test_post_appointment.this, "Please select time", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Test_post_appointment.this, AppointmentsActivity.class);
                startActivity(intent);
            }
        });



    }
}