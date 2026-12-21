package com.example.tvmag;

import android.os.Bundle;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityUpdate extends AppCompatActivity {

    EditText upTitle, upRating, upEpisode, upRec;
    String showId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        upTitle = findViewById(R.id.upTitle);
        upRating = findViewById(R.id.upRating);
        upEpisode = findViewById(R.id.upEpisode);
        upRec = findViewById(R.id.upRec);

        Intent intent = getIntent();
        if (intent != null) {
            String title = intent.getStringExtra("title");
            String rating = intent.getStringExtra("rating");
            String episodee = intent.getStringExtra("episodee");
            String rec = intent.getStringExtra("rec");
            showId = intent.getStringExtra("id");

            if (title != null) upTitle.setText(title);
            if (rating != null) upRating.setText(rating);
            if (episodee != null) upEpisode.setText(episodee);
            if (rec != null) upRec.setText(rec);
        }

        Button btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateShow();
            }
        });

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void updateShow() {
        String title = upTitle.getText().toString().trim();
        String rating = upRating.getText().toString().trim();
        String episodeText = upEpisode.getText().toString().trim();
        String rec = upRec.getText().toString().trim();

        if (title.isEmpty()) {
            upTitle.setError("חובה למלא סדרה");
            return;
        }
        if (rating.isEmpty()) {
            upRating.setError("חובה למלא דירוג");
            return;
        }
        if (episodeText.isEmpty()) {
            upEpisode.setError("חובה למלא פרק");
            return;
        }
        if (rec.isEmpty()) {
            upRec.setError("חובה למלא המלצה");
            return;
        }

        int episode = Integer.parseInt(episodeText);

        if (showId == null || FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "שגיאה: לא ניתן לעדכן", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("rating", rating);
        data.put("episode", episode);
        data.put("rec", rec);

        db.collection("users").document(uid).collection("shows").document(showId)
                .update(data)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });
    }
}