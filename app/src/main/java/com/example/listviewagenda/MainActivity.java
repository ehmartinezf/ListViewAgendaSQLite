package com.example.listviewagenda;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private ContactesDB helper;
    private SQLiteDatabase db;
    private SimpleCursorAdapter adaptador;
    private long idSeleccionat = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        helper = new ContactesDB(this);
        db = helper.getWritableDatabase();

        if (savedInstanceState != null) {
            idSeleccionat = savedInstanceState.getLong("id", -1);
        }

        adaptador = new SimpleCursorAdapter(this,
                R.layout.listitem_contacte,
                consultar(),
                new String[]{"nom", "telefon", "email"},
                new int[]{R.id.lblNom, R.id.lblTelefon, R.id.lblEmail},
                0) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View item = super.getView(position, convertView, parent);

                Cursor cursor = (Cursor) getItem(position);
                String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                String cognom = cursor.getString(cursor.getColumnIndexOrThrow("cognom"));
                String telefon = cursor.getString(cursor.getColumnIndexOrThrow("telefon"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));

                TextView lblNom = item.findViewById(R.id.lblNom);
                ImageButton btnEditar = item.findViewById(R.id.btnEditar);
                ImageButton btnEsborrar = item.findViewById(R.id.btnEsborrar);
                ImageButton btnTrucar = item.findViewById(R.id.btnTrucar);
                ImageButton btnCorreu = item.findViewById(R.id.btnCorreu);

                lblNom.setText(nom + " " + cognom);

                btnEditar.setOnClickListener(v -> {
                    obrirContacte(ContacteActivity.MODIFICAR, position);
                });

                btnEsborrar.setOnClickListener(v -> {
                    obrirContacte(ContacteActivity.ESBORRAR, position);
                });

                btnTrucar.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + telefon));
                    startActivity(intent);
                });

                btnCorreu.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_SENDTO);
                    intent.setData(Uri.parse("mailto:" + email));
                    startActivity(intent);
                });

                return item;
            }
        };

        ListView contactes = findViewById(R.id.contactes);
        Button btnAfegir = findViewById(R.id.btnAfegir);

        contactes.setAdapter(adaptador);

        contactes.setOnItemClickListener((parent, view, position, id) -> {
            obrirContacte(ContacteActivity.VEURE, position);
        });

        btnAfegir.setOnClickListener(v -> {
            obrirContacte(ContacteActivity.AFEGIR, -1);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private Cursor consultar() {
        return db.rawQuery("SELECT * FROM contactes ORDER BY _id", null);
    }

    private void obrirContacte(int mode, int position) {
        Intent intent = new Intent(this, ContacteActivity.class);
        intent.putExtra("mode", mode);
        if (position >= 0) {
            Cursor cursor = (Cursor) adaptador.getItem(position);
            idSeleccionat = adaptador.getItemId(position);
            intent.putExtra("contacte", new Contacte(
                    cursor.getString(cursor.getColumnIndexOrThrow("nom")),
                    cursor.getString(cursor.getColumnIndexOrThrow("cognom")),
                    cursor.getString(cursor.getColumnIndexOrThrow("adreca")),
                    cursor.getString(cursor.getColumnIndexOrThrow("telefon")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("data_naixement")),
                    cursor.getString(cursor.getColumnIndexOrThrow("empresa")),
                    cursor.getString(cursor.getColumnIndexOrThrow("notes"))));
        }
        startActivityForResult(intent, mode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        if (requestCode == ContacteActivity.ESBORRAR) {
            db.delete("contactes", "_id = ?", new String[]{String.valueOf(idSeleccionat)});
        } else if (requestCode == ContacteActivity.AFEGIR || requestCode == ContacteActivity.MODIFICAR) {
            Contacte contacte = (Contacte) data.getSerializableExtra("contacte");

            ContentValues valors = new ContentValues();
            valors.put("nom", contacte.getNom());
            valors.put("cognom", contacte.getCognom());
            valors.put("adreca", contacte.getAdreca());
            valors.put("telefon", contacte.getTelefon());
            valors.put("email", contacte.getEmail());
            valors.put("data_naixement", contacte.getDataNaixement());
            valors.put("empresa", contacte.getEmpresa());
            valors.put("notes", contacte.getNotes());

            if (requestCode == ContacteActivity.AFEGIR) {
                db.insert("contactes", null, valors);
            } else {
                db.update("contactes", valors, "_id = ?", new String[]{String.valueOf(idSeleccionat)});
            }
        }

        adaptador.changeCursor(consultar());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong("id", idSeleccionat);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        adaptador.changeCursor(null);
        helper.close();
        super.onDestroy();
    }
}
