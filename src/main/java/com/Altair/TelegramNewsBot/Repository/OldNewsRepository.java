package com.Altair.TelegramNewsBot.Repository;

import com.Altair.TelegramNewsBot.model.NewsModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OldNewsRepository extends JpaRepository<NewsModel, Long> {
    boolean existsByUrl(String url);
}
