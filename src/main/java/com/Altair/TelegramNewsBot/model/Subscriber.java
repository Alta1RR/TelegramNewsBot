package com.Altair.TelegramNewsBot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity(name = "subscribers")
public class Subscriber {
    @Id
    private long ChatId;

    private String firstName;

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setChatId(long chatId) {
        ChatId = chatId;
    }

    public long getChatId() {
        return ChatId;
    }

}
