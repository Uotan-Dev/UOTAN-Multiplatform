import { defineConfig } from 'vitepress'
import { withSidebar } from 'vitepress-sidebar'

// 侧边栏通用配置
const commonSidebarOptions = {
  documentRootPath: '/',
  useTitleFromFileHeading: true,
  useTitleFromFrontmatter: true,
  useFolderTitleFromIndexFile: true,
  collapsed: false,
  capitalizeFirst: true,
  excludeFiles: ['index.md']
}

// 自动适配本地预览、GitHub Pages 默认路径与自定义域名
const rawBase = process.env.VITEPRESS_BASE || '/'
const base = rawBase.endsWith('/') ? rawBase : `${rawBase}/`

// https://vitepress.dev/reference/site-config
const vitePressOptions = {
  base,
  cleanUrls: true,
  themeConfig: {
    socialLinks: [
      {
        icon: 'github',
        link: 'https://github.com/Uotan-Dev/UOTAN-Multiplatform'
      }
    ]
  },

  locales: {
    root: {
      label: 'English',
      lang: 'en-US',
      title: 'UOTAN-Multiplatform Docs',
      description: 'Standards & Docs',
      themeConfig: {
        nav: [
          { text: 'Home', link: '/' },
          { text: 'UOTAN', link: 'https://www.uotan.cn/' }
        ]
      }
    },
    'zh-CN': {
      label: '简体中文',
      lang: 'zh-CN',
      link: '/zh-CN/',
      title: 'UOTAN-Multiplatform 文档',
      description: '开发规范与技术文档',
      themeConfig: {
        nav: [
          { text: '首页', link: '/zh-CN/' },
          { text: 'UOTAN 官网', link: 'https://www.uotan.cn/' }
        ],
        outline: {
          label: '页面导航',
          level: [2, 3]
        },
        docFooter: {
          prev: '上一页',
          next: '下一页'
        },
        lastUpdated: {
          text: '最后更新于'
        },
        langMenuLabel: '切换语言',
        returnToTopLabel: '回到顶部',
        sidebarMenuLabel: '目录',
        darkModeSwitchLabel: '主题',
        lightModeSwitchTitle: '切换至浅色模式',
        darkModeSwitchTitle: '切换至深色模式'
      }
    }
  }
}

// 多语言侧边栏配置
const vitePressSidebarOptions = [
  {
    ...commonSidebarOptions,
    resolvePath: '/',
    excludeFolders: ['zh-CN']
  },
  {
    ...commonSidebarOptions,
    scanStartPath: 'zh-CN',
    basePath: '/zh-CN/',
    resolvePath: '/zh-CN/'
  }
]

export default defineConfig(
  withSidebar(vitePressOptions, vitePressSidebarOptions)
)