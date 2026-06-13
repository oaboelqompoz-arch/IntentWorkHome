package com.example.intentworkhome;
import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import com.example.intentworkhome.R;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText etName, etId;
    Spinner spinnerDept;
    RadioGroup rgGender;
    RadioButton rbMale, rbFemale;
    Button btnSelectImage, btnSubmit;
    ImageView ivProfile;

    Uri imageUri = null;
    Uri cameraImageUri = null;

    ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    ivProfile.setImageURI(imageUri);
                }
            }
    );

    ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    imageUri = cameraImageUri;
                    ivProfile.setImageURI(imageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName         = findViewById(R.id.etName);
        etId           = findViewById(R.id.etId);
        spinnerDept    = findViewById(R.id.spinnerDept);
        rgGender       = findViewById(R.id.rgGender);
        rbMale         = findViewById(R.id.rbMale);
        rbFemale       = findViewById(R.id.rbFemale);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSubmit      = findViewById(R.id.btnSubmit);
        ivProfile      = findViewById(R.id.ivProfile);

        btnSelectImage.setOnClickListener(v -> showImagePickerDialog());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo (Camera)", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Select Profile Image")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) openCamera();
                    else openGallery();
                }).show();
    }

    private void openGallery() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
                return;
            }
        }
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, 101);
            return;
        }
        try {
            File photoFile = createImageFile();
            cameraImageUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", photoFile);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
            cameraLauncher.launch(intent);
        } catch (IOException e) {
            Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss",
                Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void validateAndSubmit() {
        String name   = etName.getText().toString().trim();
        String id     = etId.getText().toString().trim();
        String dept   = spinnerDept.getSelectedItem().toString();
        int selectedGenderId = rgGender.getCheckedRadioButtonId();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (id.isEmpty()) {
            etId.setError("Student ID is required");
            return;
        }
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = (selectedGenderId == R.id.rbMale) ? "Male" : "Female";

        Intent intent = new Intent(this, SecondActivity.class);
        intent.putExtra("name",   name);
        intent.putExtra("id",     id);
        intent.putExtra("dept",   dept);
        intent.putExtra("gender", gender);
        if (imageUri != null) {
            intent.putExtra("imageUri", imageUri.toString());
        }
        startActivity(intent);
    }
}