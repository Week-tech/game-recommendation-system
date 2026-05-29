module.exports = {
  devServer: {
    // 与后端 8080 错开，避免同时启动时抢端口
    port: 8081,
    proxy: {
      '^/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
}

