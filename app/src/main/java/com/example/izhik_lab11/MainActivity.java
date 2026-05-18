package com.example.izhik_lab11;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private SQLiteDatabase database;
    private ListView listDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnPersons = findViewById(R.id.btnPersons);
        Button btnLanguages = findViewById(R.id.btnLanguages);
        Button btnCompanies = findViewById(R.id.btnCompanies);
        Button btnDevices = findViewById(R.id.btnDevices);
        listDB = findViewById(R.id.listDB);

        dbHelper = new DBHelper(this);
        database = dbHelper.getWritableDatabase();

        btnPersons.setOnClickListener(view -> showPersons());
        btnLanguages.setOnClickListener(view -> showLanguages());
        btnCompanies.setOnClickListener(view -> showCompanies());
        btnDevices.setOnClickListener(view -> showDevices());
    }

    private void showPersons() {
        showTable("SELECT name, achievement FROM persons", cursor -> {
            HashMap<String, String> row = new HashMap<>();
            row.put("title", cursor.getString(0));
            row.put("description", cursor.getString(1));
            return row;
        });
    }

    private void showLanguages() {
        showTable("SELECT name, created_year, main_use FROM languages", cursor -> {
            HashMap<String, String> row = new HashMap<>();
            row.put("title", cursor.getString(0));
            row.put("description", "Год создания: " + cursor.getInt(1) + ". Использование: " + cursor.getString(2));
            return row;
        });
    }

    private void showCompanies() {
        showTable("SELECT name, country, founded_year, product FROM companies", cursor -> {
            HashMap<String, String> row = new HashMap<>();
            row.put("title", cursor.getString(0));
            row.put("description", cursor.getString(1) + ", " + cursor.getInt(2) + ". Продукты: " + cursor.getString(3));
            return row;
        });
    }

    private void showDevices() {
        showTable("SELECT name, device_type, release_year, is_mobile FROM devices", cursor -> {
            HashMap<String, String> row = new HashMap<>();
            String mobility = cursor.getInt(3) == 1 ? "мобильное" : "стационарное";
            row.put("title", cursor.getString(0));
            row.put("description", cursor.getString(1) + ", " + cursor.getInt(2) + ", " + mobility);
            return row;
        });
    }

    private void showTable(String query, RowMapper mapper) {
        ArrayList<HashMap<String, String>> rows = new ArrayList<>();

        try (Cursor cursor = database.rawQuery(query, null)) {
            while (cursor.moveToNext()) {
                rows.add(mapper.map(cursor));
            }
        }

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                rows,
                R.layout.listview_item,
                new String[]{"title", "description"},
                new int[]{R.id.textTitle, R.id.textDescription}
        );
        listDB.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        database.close();
        dbHelper.close();
        super.onDestroy();
    }

    private interface RowMapper {
        HashMap<String, String> map(Cursor cursor);
    }
}
