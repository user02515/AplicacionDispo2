package com.ajdev.todoapp.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ajdev.todoapp.R;
import com.ajdev.todoapp.models.Task;
import com.ajdev.todoapp.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para el RecyclerView de tareas.
 * Demuestra 4.1 Interfaz de usuario: lista dinámica con ViewHolder pattern.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // ── Interfaces de callbacks ────────────────────────────────────────────────

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskCheckListener {
        void onTaskCheck(Task task, boolean checked);
    }

    // ── Campos ────────────────────────────────────────────────────────────────

    private List<Task>            tasks = new ArrayList<>();
    private OnTaskClickListener   clickListener;
    private OnTaskCheckListener   checkListener;

    // ── Constructor ───────────────────────────────────────────────────────────

    public TaskAdapter(OnTaskClickListener clickListener,
                       OnTaskCheckListener checkListener) {
        this.clickListener = clickListener;
        this.checkListener = checkListener;
    }

    // ── RecyclerView.Adapter ──────────────────────────────────────────────────

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    // ── Métodos públicos ──────────────────────────────────────────────────────

    public void setTasks(List<Task> newTasks) {
        this.tasks = new ArrayList<>(newTasks);
        notifyDataSetChanged();
    }

    public void updateTask(Task updated) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updated.getId()) {
                tasks.set(i, updated);
                notifyItemChanged(i);
                return;
            }
        }
    }

    public void removeTask(int taskId) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == taskId) {
                tasks.remove(i);
                notifyItemRemoved(i);
                return;
            }
        }
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class TaskViewHolder extends RecyclerView.ViewHolder {

        private final View     viewPriorityBar;
        private final CheckBox checkboxDone;
        private final TextView textTitle;
        private final TextView textDescription;
        private final TextView textDate;
        private final TextView textPriorityBadge;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            viewPriorityBar   = itemView.findViewById(R.id.viewPriorityBar);
            checkboxDone      = itemView.findViewById(R.id.checkboxDone);
            textTitle         = itemView.findViewById(R.id.textTaskTitle);
            textDescription   = itemView.findViewById(R.id.textTaskDescription);
            textDate          = itemView.findViewById(R.id.textTaskDate);
            textPriorityBadge = itemView.findViewById(R.id.textPriorityBadge);
        }

        void bind(Task task) {
            // Título
            textTitle.setText(task.getTitle());

            // Descripción
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                textDescription.setText(task.getDescription());
                textDescription.setVisibility(View.VISIBLE);
            } else {
                textDescription.setVisibility(View.GONE);
            }

            // Fecha
            textDate.setText(DateUtils.formatRelative(task.getCreatedAt()));

            // Checkbox (sin disparar listener al bindear)
            checkboxDone.setOnCheckedChangeListener(null);
            checkboxDone.setChecked(task.isDone());
            checkboxDone.setOnCheckedChangeListener((btn, checked) -> {
                applyDoneStyle(checked);
                if (checkListener != null) checkListener.onTaskCheck(task, checked);
            });

            // Estilo según estado
            applyDoneStyle(task.isDone());

            // Color de prioridad
            int colorRes = getPriorityColorRes(task.getPriority());
            int drawableRes = getPriorityDrawableRes(task.getPriority());
            viewPriorityBar.setBackgroundResource(drawableRes);
            textPriorityBadge.setBackgroundResource(drawableRes);
            textPriorityBadge.setText(task.getPriorityLabel());

            // Click en la card → abrir detalle
            itemView.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onTaskClick(task);
            });
        }

        private void applyDoneStyle(boolean done) {
            if (done) {
                textTitle.setPaintFlags(textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                textTitle.setAlpha(0.5f);
            } else {
                textTitle.setPaintFlags(textTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                textTitle.setAlpha(1f);
            }
        }

        private int getPriorityDrawableRes(int priority) {
            switch (priority) {
                case Task.PRIORITY_HIGH:   return R.drawable.background_priority_high;
                case Task.PRIORITY_LOW:    return R.drawable.background_priority_low;
                default:                   return R.drawable.background_priority_medium;
            }
        }

        private int getPriorityColorRes(int priority) {
            switch (priority) {
                case Task.PRIORITY_HIGH:   return R.color.colorPriorityHigh;
                case Task.PRIORITY_LOW:    return R.color.colorPriorityLow;
                default:                   return R.color.colorPriorityMedium;
            }
        }
    }
}
