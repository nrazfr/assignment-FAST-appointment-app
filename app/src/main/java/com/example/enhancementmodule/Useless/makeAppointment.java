package com.example.enhancementmodule.Useless;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.activities.AppointmentsActivity;
import com.google.firebase.FirebaseApp;

public class makeAppointment extends AppCompatActivity {
    Spinner lecture;
    Button btAdd, btList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_make_appointment);

        lecture = findViewById(R.id.teacherSpinner);

        btAdd = findViewById(R.id.btn_create);
        btList = findViewById(R.id.btn_list);

        String[] teachers = {"Select lecture","Dr. Hafiza", "Dr. Faizan", "Prof. Ts. Dr. Zaman"};

        ArrayAdapter<String> teacherAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, teachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        lecture.setAdapter(teacherAdapter);

        btAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lectureName = lecture.getSelectedItem().toString();
                if(!lectureName.equals("") && !lectureName.equals("Select lecture")) {
                    Intent intent = new Intent(makeAppointment.this, makeAppointmentActivity.class);
                    intent.putExtra("lecture", lecture.getSelectedItem().toString());
                    startActivity(intent);
                }else{
                    Toast.makeText(makeAppointment.this, "Please select lecture!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(makeAppointment.this, AppointmentsActivity.class);
                startActivity(intent);
            }
        });
    }
}
