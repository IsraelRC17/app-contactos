package com.example.contactos;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
    private List<Contact> contacts;
    private Context context;

    public ContactAdapter(Context context, List<Contact> contacts) {
        this.context = context;
        this.contacts = contacts;
    }

    public void updateList(List<Contact> newContacts) {
        contacts = newContacts;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.nameText.setText(contact.getName());
        holder.numberText.setText(contact.getNumber());

        holder.contactActions.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (holder.contactActions.getVisibility() == View.GONE) {
                holder.contactActions.setVisibility(View.VISIBLE);
            } else {
                holder.contactActions.setVisibility(View.GONE);
            }
        });

        holder.callButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + contact.getNumber()));
            context.startActivity(intent);
        });

        holder.smsButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, SMSChatActivity.class);
            intent.putExtra("contact_number", contact.getNumber());
            context.startActivity(intent);
        });

        holder.whatsappButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Escribir mensaje para WhatsApp");

            final EditText input = new EditText(context);
            input.setHint("Escribe tu mensaje aquí...");
            builder.setView(input);

            builder.setPositiveButton("Enviar", (dialog, which) -> {
                String message = input.getText().toString();
                if (!message.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + contact.getNumber() + "&text=" + Uri.encode(message)));
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "Escribe un mensaje antes de enviarlo.", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, numberText;
        ImageButton callButton, smsButton, whatsappButton;
        LinearLayout contactActions;

        ViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.contact_name);
            numberText = itemView.findViewById(R.id.contact_number);
            callButton = itemView.findViewById(R.id.call_button);
            smsButton = itemView.findViewById(R.id.sms_button);
            whatsappButton = itemView.findViewById(R.id.whatsapp_button);
            contactActions = itemView.findViewById(R.id.contact_actions);
        }
    }
}
