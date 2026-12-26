<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# CodeTally Changelog

## [Unreleased]

## [0.0.3] - 2026-12-26
### Fixed
- 修复在 Android Studio Rabbit 2 | 2026.2.2（平台 262）上发起/取消统计可能抛 `NoSuchMethodError` 的问题：改用显式 `Job.cancel(null)`，避免平台 263 协程库生成的 `Job.cancel$default` 调用（0.0.2 的构建产物存在该调用，262 平台用户请使用 0.0.3）

## [0.0.2] - 2026-12-03

### Added

- 新增 Rust（`.rs`）统计：文件数、总行数、代码行、注释行、空行与 `fn` 函数数
- 自动排除 Cargo 包的 `target` 输出目录（同级存在 `Cargo.toml` 时生效），与 Gradle `build` 目录规则一致

### Changed

- 构建与验证目标升级到 Android Studio Stingray 1 | 2026.3.1（平台 263），同时继续支持 Rabbit 2 | 2026.2.2（平台 262）

## [0.0.1] - 2026-11-07

### Added

- 按文件类型（Kotlin、Java、C/C++、XML）统计文件数、总行数、代码行、注释行、空行与函数数，并给出全部合计
- 统计范围：整个项目，或在项目视图中右键统计所选目录/文件
- “代码统计”工具窗口：按语言汇总表 + 文件明细表，支持排序、按语言筛选、双击打开文件
- 数字格式切换：原始 / 千分位 / 中文（万/亿），悬停显示精确值
- 自动排除库、生成源码、Gradle `build` 输出与所有隐藏缓存目录（`.gradle`、`.gradle-user`、`.idea`、`.cxx` 等）
- 项目级自定义排除文件夹：设置页（Settings › Tools › CodeTally 代码统计）与项目视图右键菜单，保存在 `.idea/codetally.xml`
- 函数数基于轻量词法分析，不依赖语言插件，未安装 C/C++ 支持时同样可用

[Unreleased]: https://github.com/yyhh73144-max/CodeTally/compare/v0.0.2...HEAD
[0.0.2]: https://github.com/yyhh73144-max/CodeTally/compare/v0.0.1...v0.0.2
[0.0.1]: https://github.com/yyhh73144-max/CodeTally/commits/v0.0.1
