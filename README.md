# noxshell

NOX Shell 提供 SSH 终端和 AI 助手。前端在 `client`，Tauri 桌面端在 `client/src-tauri`，Java 后端在 `server`。

## 本地准备

使用 JDK 17、Maven、Node.js、npm 和 MySQL。Windows 一键启动还需要 Python 的 `pythonw.exe` 和任务计划服务。

- 在 MySQL 中创建 `nox_shell` 数据库并导入 `server/docs/dev-ops/mysql/sql/nox-shell.sql`。已有数据库可通过 `DB_URL` 指定。旧版 `walissh.sql` 会删除并重建同名表。
- 在启动后端的 PowerShell 中设置 `DB_USERNAME`、`DB_PASSWORD`、`DEEPSEEK_API_KEY` 和 `NOX_SHELL_SECRET_KEY`。参考 `.env.example`，Spring Boot 不会自动读取该文件。
- 使用已有数据库时，继续使用原加密密钥，否则无法解密已保存的连接。也支持旧环境变量 `WALISSH_SECRET_KEY`。
- 默认模型为 `deepseek-flash`，通过 `MODEL_NAME`、`MODEL_BASE_URL` 调整。SSH 连接信息在前端填写。可选的百度 MCP 示例使用 `BAIDU_API_KEY`。

## 构建

在项目根目录打开 PowerShell，依次执行以下命令。Maven 使用项目的 `maven-settings.xml`，联网时走本机 7897 代理。

```powershell
mvn -s .\maven-settings.xml -f .\server\pom.xml -DskipTests package
Set-Location client
npm ci --proxy http://127.0.0.1:7897 --https-proxy http://127.0.0.1:7897
npm run build
```

## 启动

双击根目录的 `一键启动.bat`，就绪后自动打开 [前端页面](http://127.0.0.1:5173/)。前端将 `/api` 转发到本机 8091 端口。修改后端地址时，在启动前设置 `NOX_SHELL_PROXY_TARGET`。

启动脚本会复用已经监听 5173 或 8091 的服务。切换到这个目录运行时，先确认这两个端口上的服务来自哪个目录。启动日志在项目根目录的 `server-run.log` 和 `client-run.log`。

## 功能说明

- [聊天模式](docs/chat-modes.md)
- [Agent 命令权限](docs/Agent权限说明.md)
- [增强模式跨对话长期记忆设计](docs/增强模式跨对话长期记忆设计.md)
