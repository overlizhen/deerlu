# 保留堆栈行号与文件名，便于定位 release 崩溃/异常
-keepattributes SourceFile,LineNumberTable

# Ktor
# Keep ServiceLoader implementations (OkHttp engine discovery + kotlinx-json provider).
-keep class io.ktor.client.engine.okhttp.*EngineContainer { *; }
-keep class io.ktor.serialization.kotlinx.json.*ExtensionProvider { *; }
-keepclassmembers class io.ktor.** { volatile <fields>; }
-dontwarn io.ktor.**

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.deerlu.app.**$$serializer { *; }
-keepclassmembers class com.deerlu.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.deerlu.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# OkHttp
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ── wash 模块 Gson 数据模型：release R8 混淆会改字段名导致 Gson 反序列化失败（code/msg/data 变 null，如发验证码误报「发送失败」）──
-keep class com.srap.wash.logic.model.** { *; }
-keep class com.srap.wash.logic.state.Code { *; }
-keep class com.srap.wash.logic.state.CodeAdapter { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.srap.wash.**
