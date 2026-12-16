package com.digitalfuture.vacancy.route;

import com.digitalfuture.vacancy.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationRoute extends RouteBuilder {

    private final NotificationService notificationService;

    @Override
    public void configure() throws Exception {

        onException(Exception.class)
                .log("Ошибка в маршруте рассылки: ${exception.message}")
                .handled(true);

        // from("cron:dailyNotification?schedule=0+0+9+*+*+?") // "0+0+9+*+*+?" — ежедневно в 09:00:00
        from("cron:dailyNotification?schedule=0/30+*+*+*+*+?") // каждые 30 секунд
                .routeId("dailyNotificationRoute")
                .log("Запуск ежедневной рассылки уведомлений о новых вакансиях")
                .bean(notificationService, "sendDailyNotifications")
                .log("Ежедневная рассылка завершена");
    }
}