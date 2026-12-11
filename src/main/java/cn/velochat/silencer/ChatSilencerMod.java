package cn.velochat.silencer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.SignedMessageBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ChatSilencerMod implements ModInitializer {
    public static final String MOD_ID = "fabric-chat-silencer";

    private static final Logger LOGGER = LoggerFactory.getLogger("ChatSilencer");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config config = Config.load();

    @Override
    public void onInitialize() {
        LOGGER.info(
                "[ChatSilencer] 初始化 | enabled={} | logChat={} | bypassPrefixes={}",
                config.enabled(),
                config.logChat(),
                config.bypassPrefixes()
        );

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!config.enabled()) {
                return true;
            }

            String content = plain(message);
            for (String prefix : config.bypassPrefixes()) {
                if (prefix != null && !prefix.isBlank() && content.startsWith(prefix)) {
                    return true;
                }
            }

            if (config.logChat()) {
                LOGGER.info(
                        "[ChatSilencer] 已吞掉子服聊天 | 玩家={} | 内容={}",
                        sender != null ? sender.getName().getString() : "?",
                        content
                );
            }
            return false;
        });

        LOGGER.info("[ChatSilencer] 已注册 ALLOW_CHAT_MESSAGE 监听器；玩家聊天将不在子服广播。");
    }

    private static String plain(PlayerChatMessage message) {
        if (message == null) {
            return "";
        }
        try {
            SignedMessageBody body = message.signedBody();
            if (body != null && body.content() != null && !body.content().isEmpty()) {
                return body.content();
            }
        } catch (RuntimeException ignored) {
        }
        try {
            Component unsigned = message.unsignedContent();
            if (unsigned != null) {
                return unsigned.getString();
            }
        } catch (RuntimeException ignored) {
        }
        return "";
    }

    public static Config config() {
        return config;
    }

    public record Config(boolean enabled, boolean logChat, List<String> bypassPrefixes) {
        private static final Path CONFIG_PATH = Path.of("config", "fabric-chat-silencer.json");

        static Config load() {
            Config defaults = new Config(true, true, List.of());
            if (!Files.exists(CONFIG_PATH)) {
                save(defaults);
                return defaults;
            }
            try {
                String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
                Config parsed = GSON.fromJson(json, Config.class);
                if (parsed == null || parsed.bypassPrefixes() == null) {
                    return defaults;
                }
                return parsed;
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("[ChatSilencer] 读取配置失败，使用默认值：{}", e.getMessage());
                return defaults;
            }
        }

        static void save(Config cfg) {
            try {
                Files.createDirectories(CONFIG_PATH.getParent());
                Files.writeString(CONFIG_PATH, GSON.toJson(cfg), StandardCharsets.UTF_8);
                LOGGER.info("[ChatSilencer] 已生成默认配置 {}", CONFIG_PATH.toAbsolutePath());
            } catch (IOException e) {
                LOGGER.warn("[ChatSilencer] 写入默认配置失败：{}", e.getMessage());
            }
        }
    }
}
