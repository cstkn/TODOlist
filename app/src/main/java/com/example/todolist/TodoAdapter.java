package com.example.todolist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {
    private List<TodoItem> todoList;
    private OnTodoClickListener listener;

    public interface OnTodoClickListener {
        void onTodoClick(int position);
        void onTodoLongClick(int position);
        void onTodoCheckChanged(int position, boolean isChecked);
    }

    public TodoAdapter(List<TodoItem> todoList, OnTodoClickListener listener) {
        this.todoList = todoList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TodoItem todo = todoList.get(position);

        holder.titleTextView.setText(todo.getTitle());
        holder.descriptionTextView.setText(todo.getDescription());
        holder.dueDateTimeTextView.setText(todo.getDueDateTime());
        holder.checkBox.setChecked(todo.isCompleted());

        // 设置已完成事项的样式
        if (todo.isCompleted()) {
            holder.titleTextView.setAlpha(0.6f);
            holder.titleTextView.setPaintFlags(holder.titleTextView.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            holder.descriptionTextView.setAlpha(0.6f);
            holder.dueDateTimeTextView.setAlpha(0.6f);
            holder.cardView.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.light_grey));
        } else {
            holder.titleTextView.setAlpha(1f);
            holder.titleTextView.setPaintFlags(holder.titleTextView.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            holder.descriptionTextView.setAlpha(0.8f);
            holder.dueDateTimeTextView.setAlpha(0.8f);
            holder.cardView.setCardBackgroundColor(holder.itemView.getResources().getColor(android.R.color.white));
        }

        // 点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTodoClick(position);
            }
        });

        // 长按事件
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onTodoLongClick(position);
            }
            return true;
        });

        // 复选框状态变化
        holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (listener != null) {
                    listener.onTodoCheckChanged(position, isChecked);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    public void updateData(List<TodoItem> newTodoList) {
        todoList = newTodoList;
        notifyDataSetChanged();
    }

    public TodoItem getTodoAt(int position) {
        return todoList.get(position);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView titleTextView;
        TextView descriptionTextView;
        TextView dueDateTimeTextView;
        CheckBox checkBox;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            titleTextView = itemView.findViewById(R.id.title_text_view);
            descriptionTextView = itemView.findViewById(R.id.description_text_view);
            dueDateTimeTextView = itemView.findViewById(R.id.due_date_time_text_view);
            checkBox = itemView.findViewById(R.id.check_box);
        }
    }
}