package com.example.contactos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private Button openWhatsAppButton;
    private Button openSmsButton;
    private Button openContactsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar botones de la UI
        openWhatsAppButton = findViewById(R.id.open_whatsapp_button);
        openSmsButton = findViewById(R.id.open_sms_button);
        openContactsButton = findViewById(R.id.open_contacts_button);

        // Solicitar permisos necesarios
        requestPermissions();

        // Configurar listeners para los botones
        openWhatsAppButton.setOnClickListener(v -> openWhatsAppChat());
        openSmsButton.setOnClickListener(v -> openSmsChat());
        openContactsButton.setOnClickListener(v -> openContacts());
    }

    private void requestPermissions() {
        String[] permissions = {
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.SEND_SMS,
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
        };

        // Solicita permisos si alguno no está concedido
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, 1);
                return;
            }
        }
    }

    private void openWhatsAppChat() {
        try {
            Intent intent = new Intent(this, WhatsAppChatActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSmsChat() {
        try {
            Intent intent = new Intent(this, SMSChatActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void openContacts() {
        try {
            Intent intent = new Intent(this, ContactsActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir contactos", Toast.LENGTH_SHORT).show();
        }
    }
}
