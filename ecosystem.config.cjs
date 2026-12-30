module.exports = {
  apps: [
    {
      name: 'webapp',
      script: 'java',
      args: '-jar target/ROOT.war',
      env: { PORT: '3000', NODE_ENV: 'development' },
      watch: false,
      instances: 1,
      exec_mode: 'fork',
      max_memory_restart: '1G'
    }
  ]
}
