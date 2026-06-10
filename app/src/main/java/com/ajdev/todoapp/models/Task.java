package com.ajdev.todoapp.models;

import java.io.Serializable;

/**
 * Modelo de datos para una Tarea.
 * Implementa Serializable para pasarlo entre Activities via Intent.
 */
public class Task implements Serializable {

    // Prioridades
    public static final int PRIORITY_HIGH   = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_LOW    = 2;

    private int     id;
    private String  title;
    private String  description;
    private boolean done;
    private int     priority;      // 0=Alta, 1=Media, 2=Baja
    private long    createdAt;     // timestamp en milisegundos

    // Constructor vacío requerido por SQLite helper
    public Task() {}

    public Task(String title, String description, int priority) {
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.done        = false;
        this.createdAt   = System.currentTimeMillis();
    }

    // ── Getters y Setters ──────────────────────────────────────────────────────

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }

    public String getTitle()               { return title; }
    public void setTitle(String title)     { this.title = title; }

    public String getDescription()         { return description; }
    public void setDescription(String d)   { this.description = d; }

    public boolean isDone()                { return done; }
    public void setDone(boolean done)      { this.done = done; }

    public int getPriority()               { return priority; }
    public void setPriority(int priority)  { this.priority = priority; }

    public long getCreatedAt()             { return createdAt; }
    public void setCreatedAt(long t)       { this.createdAt = t; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Devuelve el nombre de la prioridad en español */
    public String getPriorityLabel() {
        switch (priority) {
            case PRIORITY_HIGH:   return "Alta";
            case PRIORITY_MEDIUM: return "Media";
            case PRIORITY_LOW:    return "Baja";
            default:              return "Media";
        }
    }
}
