# Cadence — keep Room entities & DAOs, strip the rest aggressively for 2 GB RAM target.
-keep class com.cadence.accountability.data.** { *; }
-keep class * extends androidx.room.Entity { *; }
-dontwarn androidx.room.**
