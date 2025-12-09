package com.example.todolist;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTodoActivity extends AppCompatActivity {
    private EditText titleEditText;
    private EditText descriptionEditText;
    private Button dateTimeButton;
    private TextInputLayout titleInputLayout;

    private TodoDatabaseHelper dbHelper;
    private Calendar selectedDateTime;
    private SimpleDateFormat dateFormat;
    private boolean isEditMode = false;
    private int todoId = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_todo);

        // 设置Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("新增待办事项");

        // 初始化数据库
        dbHelper = TodoDatabaseHelper.getInstance(this);

        // 初始化视图
        titleInputLayout = findViewById(R.id.title_input_layout);
        titleEditText = findViewById(R.id.title_edit_text);
        descriptionEditText = findViewById(R.id.description_edit_text);
        dateTimeButton = findViewById(R.id.date_time_button);

        // 初始化日期格式
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        selectedDateTime = Calendar.getInstance();

        // 设置默认时间（当前时间+1小时）
        selectedDateTime.add(Calendar.HOUR_OF_DAY, 1);
        updateDateTimeButton();

        // 检查是否是编辑模式
        if (getIntent().hasExtra("todo_id")) {
            isEditMode = true;
            todoId = getIntent().getIntExtra("todo_id", -1);
            loadTodoData();
            getSupportActionBar().setTitle("编辑待办事项");
        }

        // 设置日期时间选择按钮点击事件
        dateTimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDateTimePicker();
            }
        });
    }

    private void loadTodoData() {
        if (todoId != -1) {
            TodoItem todo = dbHelper.getTodo(todoId);
            titleEditText.setText(todo.getTitle());
            descriptionEditText.setText(todo.getDescription());

            try {
                // 解析保存的日期时间
                String[] parts = todo.getDueDateTime().split(" ");
                String[] dateParts = parts[0].split("-");
                String[] timeParts = parts[1].split(":");

                selectedDateTime.set(
                        Integer.parseInt(dateParts[0]),
                        Integer.parseInt(dateParts[1]) - 1,
                        Integer.parseInt(dateParts[2]),
                        Integer.parseInt(timeParts[0]),
                        Integer.parseInt(timeParts[1])
                );
                updateDateTimeButton();
            } catch (Exception e) {
                e.printStackTrace();

            }
        }
    }

    private void showDateTimePicker() {
        // 先选择日期
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(year, month, dayOfMonth);
                    // 然后选择时间
                    showTimePicker();
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateDateTimeButton();
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void updateDateTimeButton() {
        String dateTimeStr = dateFormat.format(selectedDateTime.getTime());
        dateTimeButton.setText(dateTimeStr);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_save) {
            saveTodo();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_edit, menu);
        return true;
    }

    private void saveTodo() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String dueDateTime = dateFormat.format(selectedDateTime.getTime());

        // 验证标题
        if (TextUtils.isEmpty(title)) {
            titleInputLayout.setError("标题不能为空");
            return;
        }
        titleInputLayout.setError(null);

        TodoItem todo = new TodoItem(title, description, dueDateTime);

        if (isEditMode) {
            // 更新现有事项
            todo.setId(todoId);
            dbHelper.updateTodo(todo);
            // 取消旧的通知并设置新的通知
            NotificationUtils.cancelNotification(this, todoId);
            NotificationUtils.setNotificationForTodo(this, todo);
            Toast.makeText(this, "事项已经更新", Toast.LENGTH_SHORT).show();
        } else {
            // 添加新事项
            long id = dbHelper.addTodo(todo);
            todo.setId((int) id);
            // 设置通知
            NotificationUtils.setNotificationForTodo(this, todo);
            Toast.makeText(this, "事项已添加", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}