# Sony Speed Overlay

面向 Android TV / Sony BRAVIA 的低资源实时网速全局悬浮窗。

## 功能

- 左上角单行显示下载和上传速度
- 透明背景、文字透明度 60%
- 每 1.5 秒读取 `/proc/net/dev`，不发起额外网络请求
- 前台服务保证悬浮窗在其他应用上层持续显示
- 可用电视遥控器进入设置页，选择显示或隐藏悬浮窗

## 构建

```bash
./gradlew assembleDebug
```

APK 输出于 `app/build/outputs/apk/debug/app-debug.apk`。

## 安装

```bash
adb install -r app-debug.apk
adb shell appops set com.binge.sonyspeedoverlay android:system_alert_window allow
```

首次使用时打开“实时网速”应用，使用遥控器选择“显示悬浮窗”。
