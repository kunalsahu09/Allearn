# ProGuard / R8 rules for LearnVisually AI (release builds)
# Keeps data models, Room schema classes, and reflection-based Firebase/Credential classes safe
# if isMinifyEnabled is turned on in the future.

-keepattributes *Annotation*,Signature,SourceFile,LineNumberTable

# Preserve app data models & Room entities/DAOs
-keep class com.example.data.** { *; }

# Keep AndroidX Room generated implementations
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Firebase Auth / Firestore / App Check / AI Logic classes used via reflection
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Keep Credential Manager & Google Identity token helpers
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
