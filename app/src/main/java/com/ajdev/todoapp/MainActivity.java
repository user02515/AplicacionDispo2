package com.ajdev.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ajdev.todoapp.adapters.TaskAdapter;
import com.ajdev.todoapp.database.DatabaseHelper;
import com.ajdev.todoapp.models.Task;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * 4.1 Interfaz de usuario — Activity principal.
 * Muestra lista de tareas con filtros y FAB para agregar.
 */
public class MainActivity extends AppCompatActivity {

    // Códigos de resultado
    public static final int  REQUEST_ADD  = 100;
    public static final int  REQUEST_EDIT = 101;

    // Filtros
    private static final int FILTER_ALL     = 0;
    private static final int FILTER_PENDING = 1;
    private static final int FILTER_DONE    = 2;

    // Views
    private RecyclerView            recyclerView;
    private View                    layoutEmpty;
    private TaskAdapter             adapter;

    // Data
    private DatabaseHelper          db;
    private int                     currentFilter = FILTER_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DatabaseHelper.getInstance(this);

        setupToolbar();
        setupRecyclerView();
        setupChipFilter();
        setupFab();

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar al volver de AddEdit o Detail
        loadTasks();
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerViewTasks);
        layoutEmpty  = findViewById(R.id.layoutEmpty);

        adapter = new TaskAdapter(
            task -> openDetail(task),          // click → detalle
            (task, checked) -> {               // checkbox → toggle
                db.toggleDone(task.getId(), checked);
            }
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupChipFilter() {
        ChipGroup chipGroup = findViewById(R.id.chipGroupFilter);
        Chip chipAll     = findViewById(R.id.chipAll);
        Chip chipPending = findViewById(R.id.chipPending);
        Chip chipDone    = findViewById(R.id.chipDone);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if      (id == R.id.chipAll)     currentFilter = FILTER_ALL;
            else if (id == R.id.chipPending) currentFilter = FILTER_PENDING;
            else if (id == R.id.chipDone)    currentFilter = FILTER_DONE;
            loadTasks();
        });
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        fab.setOnClickListener(v -> openAddTask());
    }

    // ── Datos ─────────────────────────────────────────────────────────────────

    private void loadTasks() {
        List<Task> tasks;
        switch (currentFilter) {
            case FILTER_PENDING: tasks = db.getPendingTasks(); break;
            case FILTER_DONE:    tasks = db.getDoneTasks();    break;
            default:             tasks = db.getAllTasks();      break;
        }
        adapter.setTasks(tasks);
        showEmptyIfNeeded(tasks.isEmpty());
    }

    private void showEmptyIfNeeded(boolean empty) {
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // ── Navegación ────────────────────────────────────────────────────────────

    private void openAddTask() {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        startActivityForResult(intent, REQUEST_ADD);
    }

    private void openDetail(Task task) {
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK, task);
        startActivityForResult(intent, REQUEST_EDIT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadTasks();
            if (requestCode == REQUEST_ADD) {
                Snackbar.make(recyclerView, getString(R.string.msg_task_saved),
                    Snackbar.LENGTH_SHORT).show();
            }
        }
    }
}
