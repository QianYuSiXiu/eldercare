package com.example.eldercare.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 基础设施配置
 * <p>
 * 负责创建全局 ChatClient Bean。这里不绑定任何默认系统提示词，
 * 而是由各业务 Service 依据自身场景显式传入 system / messages，
 * 避免「聊天角色」污染「健康分析」「评测分析」等不同语义的调用。
 * </p>
 * <p>
 * 未来若切换模型供应商（DeepSeek / 通义千问 / 企业私有模型），
 * 只需调整 application-ai.yml，业务代码无需改动。
 * </p>
 */
@Configuration
public class AiConfig {

    /**
     * 全局 ChatClient。
     * ChatClient.Builder 是原型作用域（prototype），每次注入都是独立实例，
     * 这里统一 build 成一个默认 Bean 供 AI 模块使用。
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
