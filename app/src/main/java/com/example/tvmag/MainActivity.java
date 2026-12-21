package com.example.tvmag;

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

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;
    ArrayList<Show> shows = new ArrayList<>();
    ShowAdapter adapter;
    EditText etTitle, etRating, etEpisode, etRec;
    TextView tvStatus;
    ListView lvShows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etTitle = findViewById(R.id.etTitle);
        etRating = findViewById(R.id.etRating);
        etEpisode = findViewById(R.id.etEpisode);
        tvStatus = findViewById(R.id.tvStatus);
        lvShows = findViewById(R.id.lvShows);
        etRec = findViewById(R.id.etRec);

        adapter = new ShowAdapter(this, shows);
        lvShows.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addShow();
            }
        });

        lvShows.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Show show = shows.get(position);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("ערכית סדרה")
                        .setMessage("לעדכן את \"" + show.getTitle() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteShow(show);
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .setNeutralButton("לערוך", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(MainActivity.this, ActivityUpdate.class);
                                intent.putExtra("title", show.getTitle());
                                intent.putExtra("rating", show.getCategory());
                                intent.putExtra("episodee", String.valueOf(show.getMinutes()));
                                intent.putExtra("rec", show.getRec());
                                intent.putExtra("id", show.getId());
                                startActivity(intent);
                            }
                        })
                        .show();
                return true;
            }
        });


        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadShows();
    }

    void addShow() {
        String title = etTitle.getText().toString().trim();
        String rating = etRating.getText().toString().trim();
        String episodee = etEpisode.getText().toString();
        String rec = etRec.getText().toString();
        if (title.isEmpty()) {
            etTitle.setError("חובה למלא משימה");
            return;
        }

        // Check if a show with the same title already exists in the list
        for (int i = 0; i < shows.size(); i++) {
            Show show = shows.get(i);
            if (show.getTitle() != null && show.getTitle().equalsIgnoreCase(title)) {
                etTitle.setError("הסדרה כבר קיימת ברשימה");
                return;
            }
        }

        if (rating.isEmpty()) {
            etRating.setError("חובה למלא דירוג שלך");
            return;
        }
        if (episodee.isEmpty()) {
            etEpisode.setError("חובה למלא פרק שאתה בו");
            return;
        }
        if(rec.isEmpty()) {
            etRec.setError("חובה לכתוב אם ממליץ או לא");
            return;
        }
        int episode = Integer.parseInt(episodee);

        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("rating", rating);
        data.put("episode", episode);
        data.put("rec", rec);

        tvStatus.setText("מוסיף...");
        db.collection("users").document(uid).collection("shows").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {
                        etTitle.setText("");
                        etRating.setText("");
                        etEpisode.setText("");
                        etRec.setText("");
                        loadShows();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void loadShows() {
        tvStatus.setText("טוען...");
        db.collection("users").document(uid).collection("shows").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {
                        shows.clear();
                        List<DocumentSnapshot> docs = result.getDocuments();
                        for (int i = 0; i < docs.size(); i++) {
                            DocumentSnapshot doc = docs.get(i);
                            String title = doc.getString("title");
                            String rating = doc.getString("rating");
                            Long episode = doc.getLong("episode");
                            String rec = doc.getString("rec");
                            int Episode = 0;
                            if (episode != null) {
                                Episode = episode.intValue();
                            }
                            Show show = new Show(title, rating, Episode, rec);
                            show.setId(doc.getId());
                            shows.add(show);
                        }
                        adapter.notifyDataSetChanged();
                        tvStatus.setText("במשימות: " + shows.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                    }
                });
    }

    void deleteShow(Show show) {
        db.collection("users").document(uid).collection("shows").document(show.getId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();
                        loadShows();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }
}
