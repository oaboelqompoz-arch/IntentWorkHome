package com.example.intentworkhome;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.intentworkhome.R;

public class SecondActivity extends AppCompatActivity {

    TextView tvWelcome, tvName, tvId, tvDept, tvGender;
    ImageView ivProfileDisplay;
    Button btnBack, btnShare;

    String name, id, dept, gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        tvWelcome        = findViewById(R.id.tvWelcome);
        tvName           = findViewById(R.id.tvName);
        tvId             = findViewById(R.id.tvId);
        tvDept           = findViewById(R.id.tvDept);
        tvGender         = findViewById(R.id.tvGender);
        ivProfileDisplay = findViewById(R.id.ivProfileDisplay);
        btnBack          = findViewById(R.id.btnBack);
        btnShare         = findViewById(R.id.btnShare);

        Intent intent = getIntent();
        name   = intent.getStringExtra("name");
        id     = intent.getStringExtra("id");
        dept   = intent.getStringExtra("dept");
        gender = intent.getStringExtra("gender");
        String imageUriStr = intent.getStringExtra("imageUri");

        tvWelcome.setText("Welcome, " + name);

        tvName.setText("Name: "       + name);
        tvId.setText("Student ID: "   + id);
        tvDept.setText("Department: " + dept);
        tvGender.setText("Gender: "   + gender);

        if (imageUriStr != null) {
            ivProfileDisplay.setImageURI(Uri.parse(imageUriStr));
        }

        btnBack.setOnClickListener(v -> finish());

        btnShare.setOnClickListener(v -> shareStudentInfo());
    }

    private void shareStudentInfo() {
        String shareText =
                "Student Information:\n" +
                        "Name: "       + name   + "\n" +
                        "ID: "         + id     + "\n" +
                        "Department: " + dept   + "\n" +
                        "Gender: "     + gender;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }
}