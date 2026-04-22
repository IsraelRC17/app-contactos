package com.example.contactos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

public class WhatsAppChatActivity extends AppCompatActivity {
    private EditText messageInput;
    private Button sendWhatsAppButton;
    private ImageButton cameraButton, galleryButton, cancelImageButton;
    private ImageView imagePreview;
    private Uri selectedImageUri;
    private File imageFile;
    private String contactNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_whatsapp_chat);

        messageInput = findViewById(R.id.message_input);
        sendWhatsAppButton = findViewById(R.id.send_whatsapp_button);
        cameraButton = findViewById(R.id.camera_button);
        galleryButton = findViewById(R.id.gallery_button);
        imagePreview = findViewById(R.id.image_preview);
        cancelImageButton = findViewById(R.id.cancel_image_button);

        contactNumber = getIntent().getStringExtra("contact_number");

        requestPermissions();

        sendWhatsAppButton.setOnClickListener(v -> sendWhatsAppMessage());
        galleryButton.setOnClickListener(v -> selectImageFromGallery());
        cameraButton.setOnClickListener(v -> takePhoto());
        cancelImageButton.setOnClickListener(v -> cancelImagePreview());
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
        }, 1);
    }

    private void takePhoto() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        imageFile = createImageFile();
        selectedImageUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", imageFile);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
        startActivityForResult(intent, 4);
    }

    private File createImageFile() {
        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return new File(storageDir, "IMG_" + timeStamp + ".jpg");
    }

    private void selectImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 3);
    }

    private void cancelImagePreview() {
        selectedImageUri = null;
        imagePreview.setVisibility(View.GONE);
        cancelImageButton.setVisibility(View.GONE);
    }

    private void sendWhatsAppMessage() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_STREAM, selectedImageUri);
        intent.putExtra(Intent.EXTRA_TEXT, messageInput.getText().toString());
        intent.setPackage("com.whatsapp");
        startActivity(intent);
        messageInput.setText("");
    }
}
