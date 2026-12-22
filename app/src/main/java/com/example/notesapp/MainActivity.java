package com.example.notesapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText editText, editId;
    TextView textList;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editText = findViewById(R.id.editText);
        editId = findViewById(R.id.editId);
        textList = findViewById(R.id.textList);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        DBhelper helper = new DBhelper();
        db = helper.getWritableDatabase();

        btnAdd.setOnClickListener(v -> {
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) { toast("Введите текст"); return; }
            db.execSQL("INSERT INTO notes(text) VALUES(?)", new Object[]{text});
            toast("Записано");
            refresh();
        });

        btnEdit.setOnClickListener(v -> {
            String id = editId.getText().toString();
            String text = editText.getText().toString().trim();
            if (id.isEmpty() || text.isEmpty()) { toast("Введите ID и текст"); return; }
            db.execSQL("UPDATE notes SET text=? WHERE id=?", new Object[]{text, Integer.parseInt(id)});
            toast("Изменено");
            refresh();
        });

        btnDelete.setOnClickListener(v -> {
            String id = editId.getText().toString();
            if (id.isEmpty()) { toast("Введите ID"); return; }
            db.execSQL("DELETE FROM notes WHERE id=?", new Object[]{Integer.parseInt(id)});
            toast("Удалено");
            refresh();
        });

        refresh();
    }

    void refresh() {
        StringBuilder sb = new StringBuilder();
        Cursor c = db.rawQuery("SELECT id, text FROM notes", null);
        while (c.moveToNext()) sb.append(c.getInt(0)).append(". ").append(c.getString(1)).append("\n");
        c.close();
        textList.setText(sb.toString());
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    class DBhelper extends SQLiteOpenHelper {
        DBhelper() {
            super(MainActivity.this, "notes.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase d) {
            d.execSQL("CREATE TABLE notes(id INTEGER PRIMARY KEY AUTOINCREMENT, text TEXT)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase d, int oldV, int newV) {
        }
    }
}
