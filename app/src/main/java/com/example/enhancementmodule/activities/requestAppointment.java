package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class requestAppointment extends AppCompatActivity {
    List<AppointmentData> dataList = new ArrayList<>();
    private PreferenceManager preferenceManager;
    Spinner lecture;
    Spinner time;
    Button btAdd, btList;
    ArrayAdapter<String> timeSlotAdapter;
    private FirebaseFirestore db;
    String lecturerId;
    String lecturerName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_request);


        db = FirebaseFirestore.getInstance();
        lecture = findViewById(R.id.teacherSpinner);
        time = findViewById(R.id.timeSlotSpinner);
        btAdd = findViewById(R.id.btn_create);
        btList = findViewById(R.id.btn_list);

        db.collection("users")
                .whereEqualTo("role", "lecturer")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<String> teacherNames = new ArrayList<>();
                        List<String> teacherId = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String name = document.getString("name");
                            String documentId = document.getId();
                            teacherNames.add(name);
                            teacherId.add(documentId);
                        }
                        ArrayAdapter<String> teacherAdapter = new ArrayAdapter<>(requestAppointment.this, android.R.layout.simple_spinner_item, teacherNames);
                        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        lecture.setAdapter(teacherAdapter);

                        lecture.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int i, long l) {
                                lecturerName = teacherNames.get(i);
                                lecturerId = teacherId.get(i);
                                Toast.makeText(requestAppointment.this, "Select lecturer successful ", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else {
                        Toast.makeText(requestAppointment.this, "No available lectures", Toast.LENGTH_SHORT).show();
                    }
                });

        //String[] teachers = {"Dr. Hafiza", "Dr. Faizan", "Prof. Ts. Dr. Zaman"};
        List<String> timeSlots = new ArrayList<>();
        timeSlots.add("select time");

        timeSlotAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeSlots);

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
                    DatePickerDialog datePickerDialog = new DatePickerDialog(requestAppointment.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            // After the user has selected the date, show the TimePickerDialog
                            int hour = calendar.get(Calendar.HOUR_OF_DAY);
                            int minute = calendar.get(Calendar.MINUTE);
                            TimePickerDialog timePickerDialog = new TimePickerDialog(requestAppointment.this, new TimePickerDialog.OnTimeSetListener() {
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
                preferenceManager = new PreferenceManager(getApplicationContext());
                String studentId = preferenceManager.getString(Constants.KEY_USER_ID);
                String studentName = preferenceManager.getString(Constants.KEY_NAME);
                String timeslot = time.getSelectedItem().toString();
                //check condition
                if(!lecturerName.equals("") && !timeslot.equals("") && !timeslot.equals("select time")){
                    //Not empty
                    //Initialize data
                    AppointmentData data = new AppointmentData();
                    //set text on data
                    data.setLecturerName(lecturerName);
                    data.setLecturerId(lecturerId);
                    data.setStudentId(studentId);
                    data.setStudentName(studentName);
                    data.setTime(timeslot);
                    data.setAvailable(2);
                    //Insert text in database
                    db.collection("Request_appointments")
                            .add(data)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    Toast.makeText(requestAppointment.this, "Successful", Toast.LENGTH_SHORT).show();
                                    String newDocumentId = documentReference.getId();
                                    documentReference.update("documentId", newDocumentId);
                                    Intent intent = new Intent(requestAppointment.this, AppointmentsActivity.class);
                                    startActivity(intent);
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(requestAppointment.this, "Error writing to Firestore", Toast.LENGTH_SHORT).show();
                                }
                            });

                } else {
                    Toast.makeText(requestAppointment.this, "Please select time", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(requestAppointment.this, AppointmentsActivity.class);
                startActivity(intent);
            }
        });
    }
}