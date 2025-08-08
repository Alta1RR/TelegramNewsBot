package com.Altair.TelegramNewsBot.service;

import com.Altair.TelegramNewsBot.Repository.OldNewsRepository;
import com.Altair.TelegramNewsBot.Repository.SubscriberRepository;
import com.Altair.TelegramNewsBot.model.NewsModel;
import com.Altair.TelegramNewsBot.model.Subscriber;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

@Service
public class NewsService {
    @Value("${news.base-url}")
    private String baseUrl;
    //HashSet<String> oldNewsUrls = new HashSet<>();

    private TelegramBot telegramBot;
    private SubscriberRepository subscriberRepository;
    private OldNewsRepository oldNewsRepository;

    public NewsService(TelegramBot telegramBot, SubscriberRepository subscriberRepository, OldNewsRepository oldNewsRepository){
        this.telegramBot = telegramBot;
        this.subscriberRepository = subscriberRepository;
        this.oldNewsRepository = oldNewsRepository;
    }


    // Метод для отправки новостей в сервис TelegramBot с заданным интервалом
    @Scheduled(fixedRate = 10000)
    public void scheduledNewsCheck() {
        HashSet<NewsModel> newsArray = parseNews();
        if (!newsArray.isEmpty()) {
            List<Subscriber> chatIdAllUsers = subscriberRepository.findAll();
            for(Subscriber subscriber:chatIdAllUsers) {
                for (NewsModel news : newsArray) {
                    telegramBot.SendNewsArticle(subscriber.getChatId(), news);
                }
            }
        }
    }


    public HashSet<NewsModel> parseNews() {
        try {
            // Парсинг главной страницы
            Document mainPage = Jsoup.connect(baseUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(15000)
                    .get();

            HashSet<NewsModel> newNewsUrls = new HashSet<>();
            // Собираем ссылки новости
            Elements links = mainPage.select("a[href^=/news/]");
            for (Element link : links) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println(e.getMessage());
                }

                String url = link.absUrl("href");

                // Парсинг новостей
                if (!oldNewsRepository.existsByUrl(url)) {
                    Document newsPage = Jsoup.connect(url).userAgent("Mozilla/5.0").timeout(10000).get();
                    Element titleElement = newsPage.select("h1").first();
                    Element firstParagraphElement = newsPage.select("div.topic-body__content > p:nth-of-type(1)").first();
                    Element secondParagraphElement = newsPage.select("div.topic-body__content > p:nth-of-type(2)").first();
                    //Element descriptionElement = newsPage.select("div.topic-body__content > p").first();


                    // Проверка на отсутствие заголовка или описания
                    if (titleElement != null && firstParagraphElement != null && secondParagraphElement != null) {
                        // Создание модели новости
                        NewsModel newsModel = new NewsModel();
                        newsModel.setTitle(titleElement.text());
                        String descriptionElement = firstParagraphElement.text() + "\n\n" + secondParagraphElement.text();
                        newsModel.setDescription(descriptionElement);
                        newsModel.setUrl(url);
                        oldNewsRepository.save(newsModel);
                        newNewsUrls.add(newsModel);

                    } else {
                        System.out.println("Заголовок или описание не найдено! " + url);
                    }

                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        System.out.println(e.getMessage());
                    }

                }
            }
            return newNewsUrls;
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return new HashSet<>();
        }

    }

}
