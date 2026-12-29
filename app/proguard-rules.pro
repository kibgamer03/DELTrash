# UserService создаётся Shizuku по имени в отдельном процессе: R8 не должен его менять.
-keep class com.example.deltrash.UserService { *; }
-keep class com.example.deltrash.IUserService { *; }
-keep class com.example.deltrash.IUserService$* { *; }
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-dontwarn rikka.shizuku.**
