package com.example.todolist;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TodoAdapter.OnTodoClickListener {
    private RecyclerView recyclerView;
    private TodoAdapter adapter;
    private TodoDatabaseHelper dbHelper;
    private List<TodoItem> todoList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 设置Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("我的待办清单");

        // 初始化数据库
        dbHelper = TodoDatabaseHelper.getInstance(this);

        // 初始化RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 加载数据
        loadTodos();

        // 设置FAB点击事件
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AddEditTodoActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodos();
    }

    private void loadTodos() {
        todoList = dbHelper.getAllTodos();
        adapter = new TodoAdapter(todoList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onTodoClick(int position) {
        // 点击事项可以编辑
        TodoItem todo = todoList.get(position);
        Intent intent = new Intent(this, AddEditTodoActivity.class);
        intent.putExtra("todo_id", todo.getId());
        startActivity(intent);
    }

    @Override
    public void onTodoLongClick(int position) {
        showTodoOptionsDialog(position);
    }

    @Override
    public void onTodoCheckChanged(int position, boolean isChecked) {
        TodoItem todo = todoList.get(position);
        todo.setIsCompleted(isChecked ? 1 : 0);
        dbHelper.updateTodo(todo);
        loadTodos();
        adapter.notifyItemMoved(position, todoList.size() - 1);
        showSnackbar(isChecked ? "事项已完成，已移动至底部" : "事项已标记为未完成，已移动至顶部");

        // 如果事项完成，取消通知
        if (isChecked) {
            NotificationUtils.cancelNotification(this, todo.getId());
        } else {
            // 如果重新标记为未完成，重新设置通知（如果截止时间在未来）
            NotificationUtils.setNotificationForTodo(this, todo);
        }


    }

    private void showTodoOptionsDialog(final int position) {
        CharSequence options[] = new CharSequence[]{"编辑", "删除"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择操作");
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    // 编辑
                    TodoItem todo = todoList.get(position);
                    Intent intent = new Intent(MainActivity.this, AddEditTodoActivity.class);
                    intent.putExtra("todo_id", todo.getId());
                    startActivity(intent);
                } else if (which == 1) {
                    // 删除
                    showDeleteConfirmationDialog(position);
                }
            }
        });
        builder.show();
    }

    private void showDeleteConfirmationDialog(final int position) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这个待办事项吗？")
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        TodoItem todo = todoList.get(position);
                        dbHelper.deleteTodo(todo.getId());
                        NotificationUtils.cancelNotification(MainActivity.this, todo.getId());
                        loadTodos();
                        showSnackbar("事项已删除");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showSnackbar(String message) {
        Snackbar.make(recyclerView, message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear_completed) {
            clearCompletedTodos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void clearCompletedTodos() {
        new AlertDialog.Builder(this)
                .setTitle("清除已完成事项")
                .setMessage("确定要清除所有已完成的事项吗？")
                .setPositiveButton("清除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 删除所有已完成的事项
                        for (TodoItem todo : todoList) {
                            if (todo.isCompleted()) {
                                dbHelper.deleteTodo(todo.getId());
                                NotificationUtils.cancelNotification(MainActivity.this, todo.getId());
                            }
                        }
                        loadTodos();
                        showSnackbar("已清除所有已完成事项");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}