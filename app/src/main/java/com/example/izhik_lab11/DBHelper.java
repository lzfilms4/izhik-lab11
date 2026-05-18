package com.example.izhik_lab11;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "it_tables.db";
    private static String DB_LOCATION;
    private static final int DB_VERSION = 1;
    private final Context myContext;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.myContext = context;
        DB_LOCATION = context.getApplicationInfo().dataDir + "/databases/";
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE persons (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "achievement TEXT NOT NULL)");

        db.execSQL("CREATE TABLE languages (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "created_year INTEGER NOT NULL, " +
                "main_use TEXT NOT NULL)");

        db.execSQL("CREATE TABLE companies (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "country TEXT NOT NULL, " +
                "founded_year INTEGER NOT NULL, " +
                "product TEXT NOT NULL)");

        db.execSQL("CREATE TABLE devices (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "device_type TEXT NOT NULL, " +
                "release_year INTEGER NOT NULL, " +
                "is_mobile INTEGER NOT NULL)");

        fillPersons(db);
        fillLanguages(db);
        fillCompanies(db);
        fillDevices(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS devices");
        db.execSQL("DROP TABLE IF EXISTS companies");
        db.execSQL("DROP TABLE IF EXISTS languages");
        db.execSQL("DROP TABLE IF EXISTS persons");
        onCreate(db);
    }

    private void fillPersons(SQLiteDatabase db) {
        db.execSQL("INSERT INTO persons (name, achievement) VALUES " +
                "('Сергей Брин', 'один из основателей компании Google')," +
                "('Билл Гейтс', 'основатель Microsoft')," +
                "('Стив Джобс', 'основатель Apple')," +
                "('Ада Лавлейс', 'первый программист в мире')," +
                "('Линус Торвальдс', 'создатель свободной ОС Linux')," +
                "('Энди Рубин', 'создатель Android')");
    }

    private void fillLanguages(SQLiteDatabase db) {
        db.execSQL("INSERT INTO languages (name, created_year, main_use) VALUES " +
                "('Java', 1995, 'Android-приложения и серверная разработка')," +
                "('Kotlin', 2011, 'Android-приложения')," +
                "('Python', 1991, 'анализ данных и автоматизация')," +
                "('C++', 1985, 'системное программирование')");
    }

    private void fillCompanies(SQLiteDatabase db) {
        db.execSQL("INSERT INTO companies (name, country, founded_year, product) VALUES " +
                "('Google', 'США', 1998, 'поиск, Android, облачные сервисы')," +
                "('Microsoft', 'США', 1975, 'Windows, Office, Azure')," +
                "('Apple', 'США', 1976, 'iPhone, macOS, iOS')," +
                "('JetBrains', 'Чехия', 2000, 'IntelliJ IDEA, Kotlin')");
    }

    private void fillDevices(SQLiteDatabase db) {
        db.execSQL("INSERT INTO devices (name, device_type, release_year, is_mobile) VALUES " +
                "('IBM PC', 'персональный компьютер', 1981, 0)," +
                "('iPhone', 'смартфон', 2007, 1)," +
                "('Raspberry Pi', 'одноплатный компьютер', 2012, 0)," +
                "('Pixel', 'смартфон', 2016, 1)");
    }

    private boolean checkDB() {
        File fileDB = new File(DB_LOCATION + DB_NAME);
        return fileDB.exists();
    }

    private void copyDB() {
        if (!checkDB()) {
            this.getReadableDatabase();
            try {
                copyDBFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void copyDBFile() throws IOException {
        InputStream inputStream = myContext.getAssets().open(DB_NAME);
        OutputStream outputStream = new FileOutputStream(DB_LOCATION + DB_NAME);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, length);
        }
        outputStream.flush();
        outputStream.close();
        inputStream.close();
    }
}
