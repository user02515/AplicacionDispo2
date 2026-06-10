package com.ajdev.todoapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ajdev.todoapp.models.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper SQLite que gestiona la base de datos local de tareas.
 * Demuestra el subtema 4.2 Recursos: datos persistentes en el dispositivo.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Configuración de la base de datos ─────────────────────────────────────
    private static final String DB_NAME    = "MisTareas.db";
    private static final int    DB_VERSION = 1;

    // ── Tabla de tareas ───────────────────────────────────────────────────────
    public static final String TABLE_TASKS       = "tasks";
    public static final String COL_ID            = "id";
    public static final String COL_TITLE         = "title";
    public static final String COL_DESCRIPTION   = "description";
    public static final String COL_DONE          = "done";
    public static final String COL_PRIORITY      = "priority";
    public static final String COL_CREATED_AT    = "created_at";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE_TASKS + " (" +
        COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_TITLE       + " TEXT NOT NULL, " +
        COL_DESCRIPTION + " TEXT, " +
        COL_DONE        + " INTEGER DEFAULT 0, " +
        COL_PRIORITY    + " INTEGER DEFAULT 1, " +
        COL_CREATED_AT  + " INTEGER" +
        ");";

    // Singleton
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // ── INSERT ─────────────────────────────────────────────────────────────────

    public long insertTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = taskToValues(task);
        long id = db.insert(TABLE_TASKS, null, cv);
        db.close();
        return id;
    }

    // ── SELECT ALL ────────────────────────────────────────────────────────────

    public List<Task> getAllTasks() {
        return queryTasks(null, null);
    }

    public List<Task> getPendingTasks() {
        return queryTasks(COL_DONE + " = ?", new String[]{"0"});
    }

    public List<Task> getDoneTasks() {
        return queryTasks(COL_DONE + " = ?", new String[]{"1"});
    }

    private List<Task> queryTasks(String selection, String[] selectionArgs) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
            TABLE_TASKS,
            null,
            selection,
            selectionArgs,
            null, null,
            COL_PRIORITY + " ASC, " + COL_CREATED_AT + " DESC"
        );
        if (cursor.moveToFirst()) {
            do {
                tasks.add(cursorToTask(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    // ── SELECT BY ID ──────────────────────────────────────────────────────────

    public Task getTaskById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
            TABLE_TASKS, null,
            COL_ID + " = ?", new String[]{String.valueOf(id)},
            null, null, null
        );
        Task task = null;
        if (cursor.moveToFirst()) {
            task = cursorToTask(cursor);
        }
        cursor.close();
        db.close();
        return task;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public int updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = taskToValues(task);
        int rows = db.update(TABLE_TASKS, cv, COL_ID + " = ?",
                             new String[]{String.valueOf(task.getId())});
        db.close();
        return rows;
    }

    public int toggleDone(int id, boolean done) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DONE, done ? 1 : 0);
        int rows = db.update(TABLE_TASKS, cv, COL_ID + " = ?",
                             new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public int deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_TASKS, COL_ID + " = ?",
                             new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private ContentValues taskToValues(Task task) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,       task.getTitle());
        cv.put(COL_DESCRIPTION, task.getDescription());
        cv.put(COL_DONE,        task.isDone() ? 1 : 0);
        cv.put(COL_PRIORITY,    task.getPriority());
        cv.put(COL_CREATED_AT,  task.getCreatedAt());
        return cv;
    }

    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();
        task.setId(          cursor.getInt(   cursor.getColumnIndexOrThrow(COL_ID)));
        task.setTitle(       cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
        task.setDescription( cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
        task.setDone(        cursor.getInt(   cursor.getColumnIndexOrThrow(COL_DONE)) == 1);
        task.setPriority(    cursor.getInt(   cursor.getColumnIndexOrThrow(COL_PRIORITY)));
        task.setCreatedAt(   cursor.getLong(  cursor.getColumnIndexOrThrow(COL_CREATED_AT)));
        return task;
    }

    /** Datos de ejemplo para que la app no aparezca vacía al instalarla */
    private void insertSampleData(SQLiteDatabase db) {
        String[][] samples = {
            {"Estudiar Android Studio",  "Repasar Activities, Intents y RecyclerView", "0"},
            {"Hacer el proyecto final",  "Entregar antes del viernes",                 "0"},
            {"Comprar víveres",          "Leche, pan, huevos, arroz",                  "1"},
            {"Llamar al dentista",       "",                                            "2"},
            {"Leer capítulo 5",          "Libro de Kotlin para Android",               "1"},
        };
        for (String[] s : samples) {
            ContentValues cv = new ContentValues();
            cv.put(COL_TITLE,       s[0]);
            cv.put(COL_DESCRIPTION, s[1]);
            cv.put(COL_DONE,        0);
            cv.put(COL_PRIORITY,    Integer.parseInt(s[2]));
            cv.put(COL_CREATED_AT,  System.currentTimeMillis());
            db.insert(TABLE_TASKS, null, cv);
        }
    }
}
