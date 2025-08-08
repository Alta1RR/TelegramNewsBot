package com.Altair.TelegramNewsBot.service;

import com.Altair.TelegramNewsBot.Repository.SubscriberRepository;
import com.Altair.TelegramNewsBot.configuration.BotConfiguration;
import com.Altair.TelegramNewsBot.model.NewsModel;
import com.Altair.TelegramNewsBot.model.Subscriber;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.HashSet;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private HashSet<Long> chatIdAllUsers = new HashSet<>();

    public HashSet<Long> getChatIdAllUsers() {
        return new HashSet<>(chatIdAllUsers);
    }


    final BotConfiguration configuration;
    final SubscriberRepository subscriberRepository;

    public TelegramBot(BotConfiguration configuration, SubscriberRepository subscriberRepository) {
        this.configuration = configuration;
        this.subscriberRepository = subscriberRepository;
    }

    @Override
    public String getBotUsername() {
        return configuration.getBotName();
    }

    @Override
    public String getBotToken() {
        return configuration.getToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            switch (messageText) {

                case "/start":
                    Subscriber subscriberTemp = new Subscriber();
                    subscriberTemp.setChatId(chatId);
                    subscriberTemp.setFirstName(update.getMessage().getFrom().getFirstName());
                    subscriberRepository.save(subscriberTemp);
                    sendMessage(chatId, "Здравствуйте, бот отправляет посты с новостями в реальном времени, ожидайте...");
                    break;
                case "unsubscribe":
                    subscriberRepository.deleteById(chatId);
                    sendMessage(chatId, "Ваша подписка на рассылку новостей отменена. Чтобы включить ее снова, введите /start");
                    break;
                default:
                    sendMessage(chatId, "Команда введено неверно. Попробуйте еще раз.");
            }
        }
    }

    public void SendNewsArticle(Long chatId, NewsModel newsModel) {
        String message = "<b>" + newsModel.getTitle() + "</b>" + "\n\n" +
                newsModel.getDescription();
        sendMessage(chatId, message);
    }

    public void sendMessage(Long chatId, String TextToSend) {
        SendMessage message = new SendMessage();
        message.setParseMode(ParseMode.HTML);
        message.setChatId(String.valueOf(chatId));
        message.setText(TextToSend);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

}
