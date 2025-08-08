package com.Altair.TelegramNewsBot.Repository;

import com.Altair.TelegramNewsBot.model.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {

}
