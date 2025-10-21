package com.example.sql_example_java;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

/**
 * ЛР10. Вариант №6: Software(category, name, version)
 * База SQLite: таблица software(id, category, name, version)
 * Кнопки: Добавить / Показать / Удалить (все)
 */
public class MainActivity extends AppCompatActivity {

    // ссылки на компоненты UI
    private TextView tvOutput;
    private Spinner spCategory;
    private EditText etName;
    private EditText etVersion;

    // ссылка на помощник БД
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // инициализация ссылок на виджеты
        tvOutput = findViewById(R.id.tvOutput);
        spCategory = findViewById(R.id.spCategory);
        etName = findViewById(R.id.etName);
        etVersion = findViewById(R.id.etVersion);

        // создание объекта для создания и управления версиями БД
        dbHelper = new DBHelper(this);
    }

    public void onClickAdd(View view) {
        // подготовка значений
        String category = String.valueOf(spCategory.getSelectedItem());
        String name = etName.getText().toString().trim();
        String version = etVersion.getText().toString().trim();

        if (name.isEmpty()) {
            tvOutput.setText("Введите название ПО.");
            return;
        }

        // подключаемся к БД
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // пары "столбец-значение"
        ContentValues cv = new ContentValues();
        cv.put("category", category);
        cv.put("name", name);
        cv.put("version", version);

        // вставляем запись
        long rowId = db.insert("software", null, cv);
        tvOutput.setText("Добавлена запись с id = " + rowId);

        db.close();
    }

    public void onClickSelect(View view) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        tvOutput.setText("");

        // запрос всех данных
        Cursor c = db.query("software", null, null, null, null, null, "id ASC");

        if (c.moveToFirst()) {
            int idCol = c.getColumnIndex("id");
            int catCol = c.getColumnIndex("category");
            int nameCol = c.getColumnIndex("name");
            int verCol = c.getColumnIndex("version");

            do {
                int id = c.getInt(idCol);
                String category = c.getString(catCol);
                String name = c.getString(nameCol);
                String version = c.getString(verCol);

                tvOutput.append("ID=" + id +
                        ", Категория: " + category +
                        ", Название: " + name +
                        ", Версия/год: " + version + "\n");
            } while (c.moveToNext());
        } else {
            tvOutput.append("0 rows");
        }

        c.close();
        db.close();
    }

    public void onClickDelete(View view) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deleted = db.delete("software", null, null);
        tvOutput.setText("Удалено записей: " + deleted);
        db.close();
    }

    /**
     * Вспомогательный класс для работы с SQLite (создание/обновление БД)
     * Сделан внутренним классом, ровно как в методичке ЛР10.
     */
    class DBHelper extends SQLiteOpenHelper {

        public DBHelper(Context context) {
            super(context, "software.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // создаём таблицу по требованиям варианта №6
            db.execSQL("CREATE TABLE software (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "category TEXT," +
                    "name TEXT," +
                    "version TEXT" +
                    ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // для учебной ЛР: пересоздаём таблицу
            db.execSQL("DROP TABLE IF EXISTS software");
            onCreate(db);
        }
    }
}
