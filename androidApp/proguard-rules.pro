# kotlinx.serialization and Ktor ship their own consumer rules; add app-specific keeps here.

# ML Kit (the GP Scanner's QR reader) finds its parts by name and creates them with their no-argument constructors.
# Its own rule keeps only the classes, and R8 then drops the constructors, so opening the scanner crashed release
# builds only. Keep the constructors too.
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
