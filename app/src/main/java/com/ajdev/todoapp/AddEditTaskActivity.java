package com.ajdev.todoapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.ajdev.todoapp.database.DatabaseHelper;
import com.ajdev.todoapp.models.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 4.1 Interfaz de usuario — Formulario para crear o editar una tarea.
 * Recibe una Task via Intent para modo edición; null para modo creación.
 */
public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK = "extra_task";

    private TextInputLayout    layoutTitle;
    private TextInputEditText  editTitle;
    private TextInputEditText  editDescription;
    private android.widget.RadioGroup radioGroupPriority;

    private DatabaseHelper db;
    private Task           taskToEdit; // null = modo creación
    private boolean        isEditMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db         = DatabaseHelper.getInstance(this);
        taskToEdit = (Task) getIntent().getSerializableExtra(EXTRA_TASK);
        isEditMode = (taskToEdit != null);

        setupToolbar();
        bindViews();
        if (isEditMode) populateFields();
        setupButtons();
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(
                isEditMode ? R.string.title_edit_task : R.string.title_add_task);
        }
    }

    private void bindViews() {
        layoutTitle        = findViewById(R.id.layoutTitle);
        editTitle          = findViewById(R.id.editTextTitle);
        editDescription    = findViewById(R.id.editTextDescription);
        radioGroupPriority = findViewById(R.id.radioGroupPriority);
    }

    private void populateFields() {
        editTitle.setText(taskToEdit.getTitle());
        if (taskToEdit.getDescription() != null) {
            editDescription.setText(taskToEdit.getDescription());
        }
        switch (taskToEdit.getPriority()) {
            case Task.PRIORITY_HIGH:   radioGroupPriority.check(R.id.radioHigh);   break;
            case Task.PRIORITY_LOW:    radioGroupPriority.check(R.id.radioLow);    break;
            default:                   radioGroupPriority.check(R.id.radioMedium); break;
        }
    }

    private void setupButtons() {
        MaterialButton btnSave   = findViewById(R.id.btnSave);
        MaterialButton btnCancel = findViewById(R.id.btnCancel);

        btnSave.setOnClickListener(v -> saveTask());
        btnCancel.setOnClickListener(v -> finish());
    }

    // ── Guardar ───────────────────────────────────────────────────────────────

    private void saveTask() {
        String title = editTitle.getText() != null
            ? editTitle.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            layoutTitle.setError(getString(R.string.msg_title_required));
            editTitle.requestFocus();
            return;
        }
        layoutTitle.setError(null);

        String description = editDescription.getText() != null
            ? editDescription.getText().toString().trim() : "";

        int priority = getSelectedPriority();

        if (isEditMode) {
            taskToEdit.setTitle(title);
            taskToEdit.setDescription(description);
            taskToEdit.setPriority(priority);
            db.updateTask(taskToEdit);
        } else {
            Task newTask = new Task(title, description, priority);
            db.insertTask(newTask);
        }

        setResult(RESULT_OK);
        finish();
    }

    private int getSelectedPriority() {
        int checked = radioGroupPriority.getCheckedRadioButtonId();
        if      (checked == R.id.radioHigh) return Task.PRIORITY_HIGH;
        else if (checked == R.id.radioLow)  return Task.PRIORITY_LOW;
        else                                return Task.PRIORITY_MEDIUM;
    }

    // ── Navegación ────────────────────────────────────────────────────────────

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
