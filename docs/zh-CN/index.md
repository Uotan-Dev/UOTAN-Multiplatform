---

# https://vitepress.dev/reference/default-theme-home-page

layout: home

hero:
  name: "柚坛开发"
  text: "标准与文档"
  tagline: 为 UOTAN Extra（后端）和 UOTAN-Multiplatform（前端）提供开发标准与文档规范
  actions:
    - theme: brand
      text: 快速开始
      link: /guide/getting-started
    - theme: alt
      text: 柚坛社区
      link: https://www.uotan.cn/
    - theme: alt
      text: Github
      link: https://github.com/Uotan-Dev/UOTAN-Multiplatform

features:

- title: UOTAN Extra 接口体系
  details: 基于 XenForo 构建的统一 REST API，涵盖双 Token Keystore 鉴权、强类型契约与标准错误码，完整支撑帖子、资源、版块与账号业务。
- title: 跨平台客户端架构
  details: 基于 Kotlin 与 Compose Multiplatform 打造，一套共享业务与 UI 覆盖 Android、iOS 及桌面端，集成 Ktor 网络层、Paging 3 分页与规范化状态管理。
- title: 组件库与研发规范
  details: 沉淀可复用的 Compose UI 组件、主题体系与分层 Haze 弹窗/错误呈现方案，配合前后端统一的代码规范与迁移指南，降低协作成本。

---
