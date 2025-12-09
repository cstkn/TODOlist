package com.example.todolist;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NotificationUtils {

    public static void setNotificationForTodo(Context context, TodoItem todo) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date dueDate = sdf.parse(todo.getDueDateTime());

            // 如果截止时间已过，不设置通知
            if (dueDate.before(new Date())) {
                return;
            }

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(context, TodoNotificationReceiver.class);
            intent.putExtra("title", todo.getTitle());
            intent.putExtra("dueDateTime", todo.getDueDateTime());
            intent.putExtra("todoId", todo.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    todo.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // 在截止时间触发通知
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, dueDate.getTime(), pendingIntent);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public static void cancelNotification(Context context, int todoId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, TodoNotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                todoId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }
}