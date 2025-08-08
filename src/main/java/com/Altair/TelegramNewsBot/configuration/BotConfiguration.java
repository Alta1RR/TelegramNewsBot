package com.Altair.TelegramNewsBot.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("application.properties")
public class BotConfiguration {
    @Value("${bot.name}")
    String botName;
    @Value("${bot.token}")
    String token;

    public void setBotName(String botName) {
        this.botName = botName;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getBotName() {
        return botName;
    }

    public String getToken() {
        return token;
    }
}
