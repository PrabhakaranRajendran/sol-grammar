# Keep stack traces readable and keep the app's own classes.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keep class com.prabhu.sol.** { *; }
