package com.example.listviewagenda;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ContactesDB extends SQLiteOpenHelper {

    public ContactesDB(Context context) {
        super(context, "contactes.db", null, 1);
    }

    // Només s'executa la primera vegada, quan encara no existeix la base de dades
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE contactes (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "cognom TEXT, " +
                "adreca TEXT, " +
                "telefon TEXT, " +
                "email TEXT, " +
                "data_naixement TEXT, " +
                "empresa TEXT, " +
                "notes TEXT)");

        // Contactes inicials
        inserirInicial(db, new Contacte("Juan", "García", "Calle Mayor 12", "600123456", "juan@gmail.com", "15/03/1990", "Google", "Amigo"));
        inserirInicial(db, new Contacte("María", "López", "Calle Barcelona 25", "611234567", "maria@gmail.com", "20/06/1995", "Microsoft", "Compañera de trabajo"));
        inserirInicial(db, new Contacte("Pedro", "Martínez", "Avenida Cataluña 8", "622345678", "pedro@gmail.com", "10/01/1988", "Amazon", "Vecino"));
        inserirInicial(db, new Contacte("Laura", "Fernández", "Calle Sol 3", "633456789", "laura@gmail.com", "05/12/1992", "Apple", "Amiga"));
        inserirInicial(db, new Contacte("Carlos", "Sánchez", "Plaza España 10", "644567890", "carlos@gmail.com", "22/09/1991", "Samsung", "Familia"));
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Migració pendent");
    }

    // L'_id no s'hi posa perquè el genera la base de dades
    public static ContentValues valors(Contacte contacte) {
        ContentValues valors = new ContentValues();
        valors.put("nom", contacte.getNom());
        valors.put("cognom", contacte.getCognom());
        valors.put("adreca", contacte.getAdreca());
        valors.put("telefon", contacte.getTelefon());
        valors.put("email", contacte.getEmail());
        valors.put("data_naixement", contacte.getDataNaixement());
        valors.put("empresa", contacte.getEmpresa());
        valors.put("notes", contacte.getNotes());
        return valors;
    }

    private void inserirInicial(SQLiteDatabase db, Contacte contacte) {
        db.insert("contactes", null, valors(contacte));
    }
}
