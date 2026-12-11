# Fabric Chat Silencer

一个极简的 Minecraft Fabric 服务端模组，用于拦截并取消子服的原版玩家聊天广播，把跨服聊天统一显示交给 Velocity 代理端插件 [VelocityChatBridge](https://github.com/Cookie222333/VelocityChatBridge) 处理（需在代理端配置 `backend-chat: "silent"`）。若网络中同时包含 Paper / Purpur / Folia 子服，可搭配 [PaperChatSilencer](https://github.com/Cookie222333/PaperChatSilencer) 使用。

## 兼容版本

单个 JAR 同时兼容以下 Minecraft 版本（基于 26.x 非混淆 Mojang 映射与稳定不变的 `ServerMessageEvents.ALLOW_CHAT_MESSAGE` API）：

- **Minecraft**：`26.1` / `26.1.1` / `26.1.2` / `26.2` / `26.3` / `26.4`（`>=26.1 <26.5`）
- **Fabric Loader**：`>=0.18.4`
- **Fabric API**：对应游戏版本的任意 Fabric API
- **Java**：`>=25`
- **运行环境**：仅服务端（`server`）

## 使用方法

1. 将编译好的 `fabric-chat-silencer-1.0.1.jar` 与对应版本的 **Fabric API** 放入子服 `mods/` 目录。
2. 启动服务器，首次运行会自动生成配置文件 `config/fabric-chat-silencer.json`。

### 配置文件示例

`config/fabric-chat-silencer.json`：

```json
{
  "enabled": true,
  "logChat": true,
  "bypassPrefixes": []
}
```

- `enabled`：是否启用聊天拦截（默认 `true`）。
- `logChat`：拦截后是否在子服控制台记录聊天日志（默认 `true`）。
- `bypassPrefixes`：放行前缀列表（例如 `["!"]`），以这些前缀开头的聊天不会被子服吞掉。

## 本地构建

需要 **JDK 25**：

```bash
# 默认构建（针对 26.4 编译，产物兼容 26.1 - 26.4）
./gradlew build

# 指定目标版本验证编译兼容性
./gradlew compileJava -Pminecraft_version=26.1 -Ploader_version=0.18.4 -Pfabric_api_version=0.145.1+26.1
./gradlew compileJava -Pminecraft_version=26.2 -Ploader_version=0.19.3 -Pfabric_api_version=0.161.1+26.2
./gradlew compileJava -Pminecraft_version=26.3 -Ploader_version=0.19.5 -Pfabric_api_version=0.169.0+26.3
./gradlew compileJava -Pminecraft_version=26.4 -Ploader_version=0.20.1 -Pfabric_api_version=0.169.3+26.4
```

构建产物位于 `build/libs/`。

## License

[MIT](LICENSE)
