# ── 4.3 Preparación para publicación: reglas ProGuard ────────────────────────

# Mantener el modelo serializable (se pasa entre Activities)
-keep class com.ajdev.todoapp.models.** { *; }

# Mantener DatabaseHelper
-keep class com.ajdev.todoapp.database.** { *; }

# Material Design Components
-keep class com.google.android.material.** { *; }

# AndroidX
-keep class androidx.** { *; }

# SQLite
-keep class android.database.** { *; }

# No ofuscar enums (pueden causar problemas en runtime)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Mantener Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Mantener Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
