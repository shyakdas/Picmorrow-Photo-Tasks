# Picmorrow release R8 rules.
#
# Room, Koin, Firebase, Play, ML Kit, Compose and Compose Multiplatform resources all ship their own
# consumer rules, so the app needs very few of its own. CI installs and launches the shrunk release
# APK on an emulator (scripts/release-smoke-test.sh), which catches anything R8 strips by mistake.

# Keep file names and line numbers so Crashlytics shows readable release stack traces once the
# mapping file is uploaded. Source file names are replaced to avoid leaking them.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep custom exception names, as Crashlytics recommends, so crash titles stay meaningful.
-keep public class * extends java.lang.Exception
