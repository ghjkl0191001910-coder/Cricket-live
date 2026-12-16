# Cricket Live ProGuard / R8 Keep Rules

# Preserve line numbers for readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room entities, DAOs, and Database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep domain models & Bluetooth sync codec
-keep class com.example.model.** { *; }
-keep class com.example.bluetooth.** { *; }
