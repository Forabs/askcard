# 问牌 Android

这是从微信小程序 `pages/soul-cards` 迁移出来的原生 Android 版本，使用 Kotlin + Jetpack Compose 实现，不依赖 WebView。

## 运行

```bash
cd android-app
./gradlew assembleDebug
```

Debug APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Google Play 发布

```bash
cd android-app
./gradlew clean lintDebug bundleRelease
```

Release AAB 输出位置：

```text
app/build/outputs/bundle/release/app-release.aab
```

上传密钥保存在本地：

```text
keystore/release.jks
keystore.properties
keystore/upload_certificate.pem
```

这些文件已加入 `.gitignore`，不要提交到仓库。Google Play 新应用使用 Android App Bundle，并需要启用 Play App Signing；上传 `app-release.aab` 时使用这里生成的上传密钥签名。

法律页面：

```text
https://forabs.github.io/askcard-legal/privacy.html
https://forabs.github.io/askcard-legal/terms.html
```

## 已实现

- 星空背景、尘埃、流星和光晕。
- 50 张卡牌的 270 度弧形发牌布局。
- 点击选牌和沿弧形滑动选牌。
- 轻/中/重触觉反馈。
- 开启仪式：环境变暗、卡牌聚拢、能量环、闪白。
- 结果层：全屏浮层、3D 翻牌、竖排答案展示。
- 返回键处理：结果或仪式阶段优先回到抽牌页。

## 迁移范围

首版只迁移核心抽牌体验，不包含微信模板页、登录、历史记录、后端和微信分享语义。`share.png` 已作为应用图标和后续分享占位资源保留。
