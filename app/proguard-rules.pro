# Ofuscar todo excepto lo necesario para el instalador
-keep class com.empresatools.setup.SetupActivity { *; }
-keepattributes *Annotation*
-dontwarn okhttp3.**
