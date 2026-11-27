package com.example.listviewagenda;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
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

    private static final String COLUMNES =
            "_id, nom, cognom, adreca, telefon, email, data_naixement, empresa, notes";

    private ContactesDB helper;
    private SQLiteDatabase db;
    private AdaptadorContactes adaptador;
    private long idSeleccionat = -1; // -1 significa que no hi ha cap contacte seleccionat.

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

        adaptador = new AdaptadorContactes(this, consultar());
        ListView contactes = findViewById(R.id.contactes);
        Button btnAfegir = findViewById(R.id.btnAfegir);

        contactes.setAdapter(adaptador);

        contactes.setOnItemClickListener((parent, view, position, id) -> {
            obrirContacte(ContacteActivity.VEURE, id);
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
        return db.rawQuery("SELECT " + COLUMNES + " FROM contactes ORDER BY _id", null);
    }

    private Contacte consultarContacte(long id) {
        try (Cursor cursor = db.rawQuery("SELECT " + COLUMNES + " FROM contactes WHERE _id = ?",
                new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return new Contacte(
                    cursor.getInt(cursor.getColumnIndexOrThrow("_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nom")),
                    cursor.getString(cursor.getColumnIndexOrThrow("cognom")),
                    cursor.getString(cursor.getColumnIndexOrThrow("adreca")),
                    cursor.getString(cursor.getColumnIndexOrThrow("telefon")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("data_naixement")),
                    cursor.getString(cursor.getColumnIndexOrThrow("empresa")),
                    cursor.getString(cursor.getColumnIndexOrThrow("notes")));
        }
    }

    private void obrirContacte(int mode, long id) {
        idSeleccionat = id;
        Intent intent = new Intent(this, ContacteActivity.class);
        intent.putExtra("mode", mode);
        if (id != -1) {
            intent.putExtra("contacte", consultarContacte(id));
        }
        startActivityForResult(intent, mode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        String[] seleccionat = new String[]{String.valueOf(idSeleccionat)};

        if (requestCode == ContacteActivity.AFEGIR) {
            Contacte nou = (Contacte) data.getSerializableExtra("contacte");
            db.insert("contactes", null, ContactesDB.valors(nou));
        } else if (requestCode == ContacteActivity.MODIFICAR) {
            Contacte modificat = (Contacte) data.getSerializableExtra("contacte");
            db.update("contactes", ContactesDB.valors(modificat), "_id = ?", seleccionat);
        } else if (requestCode == ContacteActivity.ESBORRAR) {
            db.delete("contactes", "_id = ?", seleccionat);
        }

        // Tornem a consultar la base de dades per refrescar la llista
        adaptador.changeCursor(consultar());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong("id", idSeleccionat);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (adaptador != null) adaptador.changeCursor(null);
        if (helper != null) helper.close();
        super.onDestroy();
    }

    class AdaptadorContactes extends SimpleCursorAdapter {

        public AdaptadorContactes(Context context, Cursor cursor) {
            super(context,
                    R.layout.listitem_contacte,
                    cursor,
                    new String[]{"nom", "telefon", "email"},
                    new int[]{R.id.lblNom, R.id.lblTelefon, R.id.lblEmail},
                    0);
        }

        @Override
        public void bindView(View item, Context context, Cursor cursor) {
            super.bindView(item, context, cursor);

            // El cursor es mou, per això guardem les dades d'aquesta fila
            long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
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
                obrirContacte(ContacteActivity.MODIFICAR, id);
            });

            btnEsborrar.setOnClickListener(v -> {
                obrirContacte(ContacteActivity.ESBORRAR, id);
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
        }
    }
}
