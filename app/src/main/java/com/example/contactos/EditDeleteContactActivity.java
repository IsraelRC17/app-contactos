package com.example.contactos;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditDeleteContactActivity extends AppCompatActivity {
    private EditText contactNumberSearch, editContactName, editContactNumber;
    private Button searchContactButton, addPhoneButton, saveContactButton, deleteContactButton;
    private String contactId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_delete_contact);

        contactNumberSearch = findViewById(R.id.contact_number_search);
        searchContactButton = findViewById(R.id.search_contact_button);
        editContactName = findViewById(R.id.edit_contact_name);
        editContactNumber = findViewById(R.id.edit_contact_number);
        addPhoneButton = findViewById(R.id.add_phone_button);
        saveContactButton = findViewById(R.id.save_contact_button);
        deleteContactButton = findViewById(R.id.delete_contact_button);

        searchContactButton.setOnClickListener(v -> searchContact());
        saveContactButton.setOnClickListener(v -> updateContact());
        deleteContactButton.setOnClickListener(v -> deleteContact());
    }

    private void searchContact() {
        String phoneNumber = contactNumberSearch.getText().toString();
        if (phoneNumber.length() != 10) {
            Toast.makeText(this, "El número debe tener 10 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                ContactsContract.CommonDataKinds.Phone.NUMBER + "=?",
                new String[]{phoneNumber},
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            contactId = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
            editContactName.setText(name);
            editContactNumber.setText(phoneNumber);
            findViewById(R.id.edit_layout).setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(this, "Contacto no encontrado", Toast.LENGTH_SHORT).show();
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    private void updateContact() {
        if (contactId == null) {
            Toast.makeText(this, "Busca primero un contacto", Toast.LENGTH_SHORT).show();
            return;
        }

        String newName = editContactName.getText().toString();
        String newNumber = editContactNumber.getText().toString();

        if (newNumber.length() != 10) {
            Toast.makeText(this, "El número debe tener 10 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(ContactsContract.CommonDataKinds.Phone.NUMBER, newNumber);

        ContentResolver resolver = getContentResolver();
        int updatedRows = resolver.update(
                ContactsContract.Data.CONTENT_URI,
                values,
                ContactsContract.Data.CONTACT_ID + "=?",
                new String[]{contactId}
        );

        if (updatedRows > 0) {
            Toast.makeText(this, "Contacto actualizado", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteContact() {
        if (contactId == null) {
            Toast.makeText(this, "Busca primero un contacto", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentResolver resolver = getContentResolver();
        Uri uri = Uri.withAppendedPath(ContactsContract.RawContacts.CONTENT_URI, contactId);
        int deletedRows = resolver.delete(uri, null, null);

        if (deletedRows > 0) {
            Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }
}
