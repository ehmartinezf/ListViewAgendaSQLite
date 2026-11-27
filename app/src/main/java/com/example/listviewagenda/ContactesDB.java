package com.example.listviewagenda;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ContactesDB extends SQLiteOpenHelper {

    public ContactesDB(Context context) {
        super(context, "contactes.db", null, 1);
    }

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

        db.execSQL("INSERT INTO contactes VALUES (1, 'Juan', 'García', 'Calle Mayor 12', '600123456', 'juan@gmail.com', '15/03/1990', 'Google', 'Amigo')");
        db.execSQL("INSERT INTO contactes VALUES (2, 'María', 'López', 'Calle Barcelona 25', '611234567', 'maria@gmail.com', '20/06/1995', 'Microsoft', 'Compañera de trabajo')");
        db.execSQL("INSERT INTO contactes VALUES (3, 'Pedro', 'Martínez', 'Avenida Cataluña 8', '622345678', 'pedro@gmail.com', '10/01/1988', 'Amazon', 'Vecino')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Migració pendent");
    }
}
