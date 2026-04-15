<!--
 * @Author: chenxuan 3157684388@qq.com
 * @Date: 2026-04-15 20:08:41
 * @LastEditors: chenxuan 3157684388@qq.com
 * @LastEditTime: 2026-04-15 20:09:36
 * @FilePath: \watchScore\README.md
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
-->
# WatchScore - 羽毛球计分应用

一款专为 Android 智能手表设计的羽毛球比赛计分应用，支持通过表冠旋转快速调节分数。

## 功能特性

- 🎾 **实时计分** - 支持双方比分实时显示与修改
- ⌚ **表冠控制** - 旋转表冠即可调节分数，操作便捷
- 👆 **触控交互** - 长按切换焦点区域，双击取消焦点
- 📳 **震动反馈** - 操作时提供触觉反馈
- 💾 **数据持久化** - 自动保存比分，应用重启后恢复
- 🏆 **大比分统计** - 追踪比赛场次胜负情况

## 操作指南

| 操作 | 功能 |
|------|------|
| 长按我方区域 | 切换焦点到我方 |
| 长按对方区域 | 切换焦点到对方 |
| 双击大比分区域 | 取消当前焦点 |
| 表冠上旋 | 增加分数 |
| 表冠下旋 | 减少分数 |
| 结束本场按钮 | 判定胜负并重置当前比分 |
| 重置分数按钮 | 清空所有比分 |

## 技术栈

- **语言**: Kotlin
- **平台**: Android Wear OS
- **最低版本**: Android 11 (API 30)
- **依赖库**: 
  - AndroidX AppCompat
  - AndroidX Activity
  - AndroidX ConstraintLayout
  - Google Play Services Wearable

## 项目结构

```
app/
├── src/main/
│   ├── java/work/chenxuan/watchscore/
│   │   ├── MainActivity.kt      # 主界面逻辑
│   │   └── ScoreManager.kt      # 分数管理器和数据持久化
│   └── res/
│       ├── layout/              # 界面布局
│       ├── drawable/            # 图标和背景
│       └── values/              # 字符串、颜色等资源
```

## 构建

```bash
./gradlew assembleDebug
```

构建产物位于 `app/build/outputs/apk/debug/` 目录。

## 版本

- **版本号**: 1.0
- **发布状态**: 开发中

---

*专为羽毛球运动设计的智能手表计分工具*
