# QQ 群邀请助手（Android 原生项目）

## 当前版本说明
- Android 原生 Kotlin 项目，界面按用户参考图采用蓝色标题栏、分区列表和底部任务控制的简洁风格。
- 好友备注与群名称由用户手动维护；当前不读取 QQ 私有数据，也不连接非公开接口。
- 无障碍服务只注册窗口切换事件，且不读取界面节点、不点击控件、不自动发送邀请。
- 每一条好友—群聊任务都需要用户打开 QQ 后自行操作，并在本应用内人工确认完成。

## 构建 APK
1. 使用 Android Studio（建议 Ladybug 或更新版本）打开本目录。
2. 等待 Gradle 同步；需要 Android SDK Platform 35 和 JDK 17 或更高版本。
3. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
4. APK 输出位置通常为 `app/build/outputs/apk/debug/app-debug.apk`。

## 安装和使用
1. 安装 APK 并打开应用。
2. 添加好友备注和群聊名称，然后勾选对象。
3. 如需启用辅助服务，点击“开启无障碍辅助权限”，在系统设置中启用“QQ群邀请助手辅助服务”。
4. 生成任务后，每次按提示打开 QQ，在 QQ 内自行完成邀请及最终确认。
5. 返回本应用，点击“我已在 QQ 完成本次邀请”记录结果。

## 隐私与限制
本项目不请求联系人、短信、存储或网络权限。当前名单只保存在应用运行期间的内存中，退出后不会保留。QQ 界面和邀请规则可能因版本而异；本工具不保证 QQ 一定允许某次邀请。


## 不安装 Android Studio：使用 GitHub 云端编译
1. 在 GitHub 创建一个新的空仓库（Repository），例如 `QQInviteAssistant`。
2. 在电脑上解压本项目 ZIP，将解压后的 `QQInviteAssistant` 文件夹中的全部内容（包括隐藏的 `.github` 文件夹）上传到仓库根目录。
3. 打开仓库的 Actions 页面，选择 `Build Android APK`，点击 `Run workflow`。
4. 等待任务完成，在该次运行页面底部的 Artifacts 中下载 `QQInviteAssistant-debug-apk`。
5. 解压下载的 artifact，即可得到 `app-debug.apk`，传到安卓手机安装。

注意：这是未签名的 debug APK，适合测试安装；发布到应用商店前需要正式签名。
