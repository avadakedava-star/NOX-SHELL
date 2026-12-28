# NOX-SHELL

NOX-SHELL 是一个把 SSH 终端和 AI Agent 放在同一工作区的运维工具。你可以手动执行命令，也可以用自然语言描述问题，让 Agent 在当前终端中收集信息、分析结果并提出处理方案。

## 使用示例

连接服务器并打开终端，在聊天框里输入：

> 检查这台服务器的负载、内存和磁盘使用情况。如果发现异常，先说明依据，再告诉我下一步该查什么。

Agent 会通过 SSH 查询服务器状态，根据实际输出判断是否需要继续排查。你可以在对话中查看工具调用和执行结果，也可以切回终端手动核实。

如果需要修改配置，可以继续说：

> 先列出要修改的文件、具体改动和验证方法，等我确认后再执行。

默认权限下，已识别的只读查询可以直接执行。修改配置、写文件和启停容器等操作需要审批。审批卡绑定当前 SSH 终端、连接和账号，批准后只执行该方案一次。终端重连导致原会话失效时，需要重新生成方案。

## 核心功能

| 功能 | 说明 |
| --- | --- |
| SSH 终端 | 管理连接、打开交互式终端，将聊天绑定到指定终端 |
| 多 Agent 协作 | 主 Agent 分派诊断与变更任务，复杂任务可由多个子 Agent 串行或并行处理 |
| 执行审计 | 通过 SSE 展示工具调用、执行结果和请求状态 |
| 命令权限 | 默认权限下先审批变更。高权限允许策略放行的操作直接执行，危险命令拦截仍然生效 |
| 后台任务 | 跟踪任务进度、取消任务或恢复核查。恢复时先检查远端作业状态，避免重复启动 |
| 对话记忆 | 增强模式加载已保存的历史消息，按需裁剪上下文，并将长期记忆用于后续对话 |

在 **设置 → 通用 → 聊天模式** 中选择模式，设置从下一条消息开始生效。

- **标准模式**（`standard`）默认启用。Google ADK Runner 使用当前会话的近期上下文处理对话和工具调用。
- **增强模式**（`enhanced`）增加意图识别、历史消息加载、上下文裁剪和长期记忆。适合跨多轮或跨会话跟进问题。

## 快速开始

以下命令以 Windows PowerShell 为例。运行 Web 版需要 JDK 17、Maven、Node.js、npm 和 MySQL 8.0。

### 1. 获取源码

```powershell
git clone https://github.com/avadakedava-star/NOX-SHELL.git
cd NOX-SHELL
```

### 2. 初始化数据库

在项目根目录执行以下命令。示例使用本机 `3307` 端口，请按实际配置调整。

```powershell
mysql -h 127.0.0.1 -P 3307 -u root -p -e "CREATE DATABASE IF NOT EXISTS nox_shell CHARACTER SET utf8mb4;"
mysql -h 127.0.0.1 -P 3307 -u root -p nox_shell -e "SOURCE server/docs/dev-ops/mysql/sql/nox-shell.sql"
```

### 3. 配置环境变量

在启动后端的 PowerShell 窗口中设置以下变量。[`.env.example`](.env.example) 提供配置示例，Spring Boot 不会自动读取该文件。

```powershell
$env:DB_URL = "jdbc:mysql://127.0.0.1:3307/nox_shell?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME = "你的数据库用户名"
$env:DB_PASSWORD = "你的数据库密码"
$env:DEEPSEEK_API_KEY = "你的模型 API Key"
$env:MODEL_BASE_URL = "https://api.deepseek.com"
$env:MODEL_NAME = "deepseek-flash"
$env:NOX_SHELL_SECRET_KEY = "用于加密 SSH 凭据的独立密钥"
```

默认配置使用 `/chat/completions` 接口。更换模型时，请选择支持工具调用的模型。

**首次部署时请生成并保存独立的加密密钥。** 如果沿用已有数据库，请将 `DB_URL` 指向原库，并继续使用原密钥，否则已保存的 SSH 凭据将无法解密。

### 4. 启动后端

```powershell
mvn -f .\server\pom.xml -DskipTests package
java -jar .\server\nox-shell-server-app\target\nox-shell-server-app.jar --spring.profiles.active=dev
```

后端默认监听 `8091`。另开一个终端检查 Agent 配置：

```powershell
Invoke-RestMethod http://127.0.0.1:8091/api/v1/query_ai_agent_config_list
```

返回 `code` 为 `0000` 且列表中包含 `SSH AI Agent`，说明后端已就绪。

### 5. 启动前端

```powershell
cd client
npm ci
npm run dev
```

打开 [http://localhost:5173](http://localhost:5173)，添加 SSH 连接并打开终端。开发模式下，Vite 将 `/api` 转发到本机 `8091`。如需修改后端地址，在启动前端前设置 `NOX_SHELL_PROXY_TARGET`。

### Windows 一键启动

完成后端打包和前端依赖安装后，可以在已设置环境变量的 PowerShell 中运行 `.\start-local.ps1`。脚本需要 `pythonw.exe`、Windows 任务计划服务及本地 `7897` 代理。环境变量已持久化时，也可以双击 `一键启动.bat`。

## 构建与部署

在 `client` 目录构建 Web 版。如果前后端使用同一域名，构建时启用同源请求：

```powershell
$env:VITE_API_SAME_ORIGIN = "true"
npm run build
```

将 `client/dist` 部署到静态文件服务器，把 `/api/` 反向代理到后端。为 `/api/v1/chat_stream` 关闭代理响应缓冲，确保浏览器实时接收 SSE 事件。

桌面版需要 Rust 和 Tauri 2 的平台构建环境。在 `client` 目录运行 `npm run tauri dev` 启动开发版，运行 `npm run tauri build` 构建安装包。

## 项目结构

前端使用 React 19、TypeScript、Vite、Zustand 和 xterm.js。后端使用 Java 17、Spring Boot 3.4.3、Google ADK 1.2.0、Spring AI、MyBatis 和 MySQL。

```text
NOX-SHELL/
├── client/                            # React 前端
│   ├── src/                           # 终端、聊天、连接管理和任务面板
│   ├── scripts/                       # 前端回归测试
│   └── src-tauri/                     # Tauri 桌面端
├── server/                            # Maven 多模块后端
│   ├── nox-shell-server-app/          # Spring Boot 入口与配置
│   ├── nox-shell-server-api/          # 服务接口与 DTO
│   ├── nox-shell-server-case/         # 增强模式对话流程
│   ├── nox-shell-server-domain/       # Agent、SSH、审批和任务逻辑
│   ├── nox-shell-server-infrastructure/ # 数据库与 SSH 实现
│   ├── nox-shell-server-trigger/      # HTTP 接口与 SSE
│   ├── nox-shell-server-types/        # 公共类型
│   └── docs/dev-ops/mysql/sql/        # 数据库初始化脚本
└── docs/                              # 功能与设计说明
```

后端 Maven 坐标为 `io.noxshell.ai:nox-shell-server:1.0`，启动类为 `io.noxshell.ai.Application`。

## 回归测试

在 `client` 目录运行前端测试：

```powershell
npm run test:chat-mode
npm run test:execution-state
npm run test:terminal-binding
npm run test:approval-continuation
```

在项目根目录运行后端定向测试：

```powershell
mvn -f .\server\pom.xml "-Dtest=ChatExecutionModeTest,AgentStreamLifecycleTest,ToolExecutionAuditTest,CommandApprovalTest,SshTerminalBindingTest" "-Dsurefire.failIfNoSpecifiedTests=false" -DfailIfNoTests=false test
```

部分后端集成测试需要真实模型、MySQL 或 SSH 测试环境。运行前请检查对应测试类的配置。

## 相关文档

- [聊天模式](docs/chat-modes.md)
- [Agent 命令权限](docs/Agent权限说明.md)
- [增强模式跨对话长期记忆设计](docs/增强模式跨对话长期记忆设计.md)
- [SSH Agent 配置](server/nox-shell-server-app/src/main/resources/agent/ssh-agent.yml)
- [后端开发环境配置](server/nox-shell-server-app/src/main/resources/application-dev.yml)
