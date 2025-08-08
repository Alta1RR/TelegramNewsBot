package com.Altair.TelegramNewsBot.service;

import com.Altair.TelegramNewsBot.Repository.OldNewsRepository;
import com.Altair.TelegramNewsBot.Repository.SubscriberRepository;
import com.Altair.TelegramNewsBot.model.NewsModel;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CleanupOldNewsService {
    NewsService newsService;
    OldNewsRepository oldNewsRepository;
    public CleanupOldNewsService(NewsService newsService, OldNewsRepository oldNewsRepository){
        this.newsService = newsService;
        this.oldNewsRepository = oldNewsRepository;
    }
    // Удаление всех новостей из БД раз в 12 часов
    @Scheduled(cron = "0 0 0/12 * * *")
    public void cleanupOldNews(){
        oldNewsRepository.deleteAll();
    }
}
