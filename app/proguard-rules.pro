# Preserve annotations and inner classes for serialization and Room under R8 Full Mode
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.**

# Keep LabTrack JSON backup DTOs intact under R8 Full Mode
-keep @kotlinx.serialization.Serializable class com.darkxwn.labtrack.domain.backup.** { *; }
-keepclassmembers class com.darkxwn.labtrack.domain.backup.** {
    *** Companion;
}

# Keep GitHub release DTOs intact under R8 Full Mode
-keep @kotlinx.serialization.Serializable class com.darkxwn.labtrack.data.update.** { *; }
-keepclassmembers class com.darkxwn.labtrack.data.update.** {
    *** Companion;
}

# Keep domain serializable models intact
-keep @kotlinx.serialization.Serializable class com.darkxwn.labtrack.domain.model.** { *; }
-keepclassmembers class com.darkxwn.labtrack.domain.model.** {
    *** Companion;
}
