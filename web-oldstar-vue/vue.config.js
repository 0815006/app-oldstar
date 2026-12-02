'use strict'
const path = require('path')

function resolve(dir) {
  return path.join(__dirname, dir)
}

const port = process.env.port || 8089 // dev port

module.exports = {
  publicPath: './',
  outputDir: 'dist',
  assetsDir: 'static',
  lintOnSave: false,
  productionSourceMap: false,
  devServer: {
    port: port,
    open: true,
    overlay: {
      warnings: false,
      errors: true
    },
    // 消除 Chrome "Permissions policy violation: unload" 警告：
    // webpack-dev-server 的 sockjs-client（HMR 客户端）注册了 unload 事件，
    // 新版 Chrome 默认策略不再允许，通过响应头显式放行 localhost 来源
    headers: {
      'Permissions-Policy': 'unload=(self "http://localhost:8089")'
    },
    proxy: {
      '/api': {
        target: 'http://localhost:8099',
        changeOrigin: true
      }
    }
  },
  configureWebpack: {
    resolve: {
      alias: {
        '@': resolve('src')
      }
    }
  }
}
