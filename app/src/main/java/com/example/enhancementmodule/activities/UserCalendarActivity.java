package com.example.enhancementmodule.activities;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserCalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView upcomingEventTextView;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_calendar);

        calendarView = findViewById(R.id.calendarView);
        upcomingEventTextView = findViewById(R.id.upcomingEventTextView);

        db = FirebaseFirestore.getInstance();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selectedDate = formatDate(year, month + 1, dayOfMonth);
            fetchEventDetailsForDate(selectedDate);
        });
    }

    private void fetchEventDetailsForDate(String selectedDate) {
        db.collection("Request_appointments")
                .whereEqualTo("date", selectedDate)
                .whereEqualTo("available", 0)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<AppointmentData> appointments = new ArrayList<>();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            AppointmentData data = document.toObject(AppointmentData.class);
                            data.setDocumentId(document.getId()); // Set the document ID
                            appointments.add(data);
                        }

                        displayEventDetails(appointments, selectedDate);
                    } else {
                        // Handle errors
                        upcomingEventTextView.setText("Error fetching events");
                    }
                });
    }

    private void displayEventDetails(List<AppointmentData> appointments, String selectedDate) {
        StringBuilder eventDetails = new StringBuilder();

        for (AppointmentData data : appointments) {
            eventDetails.append(data.getLecturerName()).append(": ").append(data.getTime()).append("\n");
        }

        if (eventDetails.length() > 0) {
            upcomingEventTextView.setText("Upcoming Events for " + selectedDate + ":\n" + eventDetails.toString());
        } else {
            upcomingEventTextView.setText("No events for " + selectedDate);
        }
    }

    private String formatDate(int year, int month, int day) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Date date = new Date(year - 1900, month - 1, day);
        return sdf.format(date);
    }
}
