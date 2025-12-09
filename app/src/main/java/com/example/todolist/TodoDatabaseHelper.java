package com.example.todolist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class TodoDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "todo.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TODOS = "todos";
    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_DUE_DATE_TIME = "dueDateTime";
    private static final String COLUMN_IS_COMPLETED = "isCompleted";

    private static TodoDatabaseHelper instance;

    public static synchronized TodoDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new TodoDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private TodoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TODOS_TABLE = "CREATE TABLE " + TABLE_TODOS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT NOT NULL,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_DUE_DATE_TIME + " TEXT,"
                + COLUMN_IS_COMPLETED + " INTEGER DEFAULT 0)";
        db.execSQL(CREATE_TODOS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODOS);
        onCreate(db);
    }

    public long addTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, todo.getTitle());
        values.put(COLUMN_DESCRIPTION, todo.getDescription());
        values.put(COLUMN_DUE_DATE_TIME, todo.getDueDateTime());
        values.put(COLUMN_IS_COMPLETED, todo.getIsCompleted());

        long id = db.insert(TABLE_TODOS, null, values);
        db.close();
        return id;
    }

    public TodoItem getTodo(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODOS,
                new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_DESCRIPTION, COLUMN_DUE_DATE_TIME, COLUMN_IS_COMPLETED},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null, null);

        if (cursor != null)
            cursor.moveToFirst();

        TodoItem todo = new TodoItem(
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
        );
        todo.setId(cursor.getInt(0));
        todo.setIsCompleted(cursor.getInt(4));
        cursor.close();
        return todo;
    }

    public List<TodoItem> getAllTodos() {
        List<TodoItem> todoList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TODOS +
                " ORDER BY " + COLUMN_IS_COMPLETED + " ASC, " +  // 未完成(0)的在前
                COLUMN_DUE_DATE_TIME + " ASC";                    // 再按截止时间正序

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                TodoItem todo = new TodoItem();
                todo.setId(cursor.getInt(0));
                todo.setTitle(cursor.getString(1));
                todo.setDescription(cursor.getString(2));
                todo.setDueDateTime(cursor.getString(3));
                todo.setIsCompleted(cursor.getInt(4));
                todoList.add(todo);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return todoList;
    }

    public int updateTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, todo.getTitle());
        values.put(COLUMN_DESCRIPTION, todo.getDescription());
        values.put(COLUMN_DUE_DATE_TIME, todo.getDueDateTime());
        values.put(COLUMN_IS_COMPLETED, todo.getIsCompleted());

        return db.update(TABLE_TODOS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(todo.getId())});
    }

    public void deleteTodo(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TODOS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getTodosCount() {
        String countQuery = "SELECT * FROM " + TABLE_TODOS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }
}