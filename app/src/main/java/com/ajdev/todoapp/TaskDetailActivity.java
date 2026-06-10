package com.ajdev.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.ajdev.todoapp.database.DatabaseHelper;
import com.ajdev.todoapp.models.Task;
import com.ajdev.todoapp.utils.DateUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

/**
 * 4.1 Interfaz de usuario — Pantalla de detalle de una tarea.
 * Permite ver, cambiar estado, editar y eliminar.
 */
public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK = "extra_task";

    private android.widget.TextView textTitle;
    private android.widget.TextView textDescription;
    private android.widget.TextView textStatus;
    private android.widget.TextView textPriority;
    private android.widget.TextView textDate;
    private MaterialButton           btnToggleStatus;
    private MaterialButton           btnEdit;
    private MaterialButton           btnDelete;

    private DatabaseHelper db;
    private Task           task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        db   = DatabaseHelper.getInstance(this);
        task = (Task) getIntent().getSerializableExtra(EXTRA_TASK);

        if (task == null) { finish(); return; }

        setupToolbar();
        bindViews();
        populateDetail();
        setupButtons();
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_detail);
        }
    }

    private void bindViews() {
        textTitle       = findViewById(R.id.textDetailTitle);
        textDescription = findViewById(R.id.textDetailDescription);
        textStatus      = findViewById(R.id.textDetailStatus);
        textPriority    = findViewById(R.id.textDetailPriority);
        textDate        = findViewById(R.id.textDetailDate);
        btnToggleStatus = findViewById(R.id.btnToggleStatus);
        btnEdit         = findViewById(R.id.btnEdit);
        btnDelete       = findViewById(R.id.btnDelete);
    }

    private void populateDetail() {
        // Refrescar desde BD para tener datos actualizados
        task = db.getTaskById(task.getId());
        if (task == null) { finish(); return; }

        textTitle.setText(task.getTitle());

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            textDescription.setText(task.getDescription());
            textDescription.setVisibility(View.VISIBLE);
        } else {
            textDescription.setVisibility(View.GONE);
        }

        // Estado
        if (task.isDone()) {
            textStatus.setText(R.string.status_done);
            textStatus.setTextColor(ContextCompat.getColor(this, R.color.colorStatusDone));
            btnToggleStatus.setText(R.string.btn_mark_pending);
        } else {
            textStatus.setText(R.string.status_pending);
            textStatus.setTextColor(ContextCompat.getColor(this, R.color.colorStatusPending));
            btnToggleStatus.setText(R.string.btn_mark_done);
        }

        // Prioridad
        textPriority.setText(task.getPriorityLabel());
        int prioColor;
        switch (task.getPriority()) {
            case Task.PRIORITY_HIGH: prioColor = R.color.colorPriorityHigh;   break;
            case Task.PRIORITY_LOW:  prioColor = R.color.colorPriorityLow;    break;
            default:                 prioColor = R.color.colorPriorityMedium; break;
        }
        textPriority.setTextColor(ContextCompat.getColor(this, prioColor));

        // Fecha
        textDate.setText(DateUtils.formatFull(task.getCreatedAt()));
    }

    private void setupButtons() {
        // Toggle estado
        btnToggleStatus.setOnClickListener(v -> {
            boolean newDone = !task.isDone();
            db.toggleDone(task.getId(), newDone);
            task.setDone(newDone);
            populateDetail();
            setResult(RESULT_OK);
            String msg = newDone ? getString(R.string.status_done)
                                 : getString(R.string.status_pending);
            Snackbar.make(btnToggleStatus, msg, Snackbar.LENGTH_SHORT).show();
        });

        // Editar
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra(AddEditTaskActivity.EXTRA_TASK, task);
            startActivityForResult(intent, MainActivity.REQUEST_EDIT);
        });

        // Eliminar
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                db.deleteTask(task.getId());
                setResult(RESULT_OK);
                finish();
            })
            .setNegativeButton(R.string.dialog_no, null)
            .show();
    }

    // ── Navegación ────────────────────────────────────────────────────────────

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            populateDetail(); // recargar si se editó
            setResult(RESULT_OK);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
