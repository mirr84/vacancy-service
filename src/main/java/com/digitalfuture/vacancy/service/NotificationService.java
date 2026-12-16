package com.digitalfuture.vacancy.service;

import com.digitalfuture.vacancy.entity.Subscriber;
import com.digitalfuture.vacancy.entity.Vacancy;
import com.digitalfuture.vacancy.repository.SubscriberRepository;
import com.digitalfuture.vacancy.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final VacancyRepository vacancyRepository;
    private final SubscriberRepository subscriberRepository;
    private final ProducerTemplate producerTemplate;

    public void sendDailyNotifications() {

        // Берём все неотправленные вакансии (notified = false)
        List<Vacancy> newVacancies = vacancyRepository.findByNotifiedFalse();
        if (newVacancies.isEmpty()) {
            log.info("Нет новых вакансий для рассылки");
            return;
        }

        int sentCount = 0;

        for (Vacancy vacancy : newVacancies) {

            // Для каждой вакансии находим подписчиков с совпадающими должностью и городом
            List<Subscriber> subscribers = subscriberRepository
                    .findByInterestedPositionAndCity(vacancy.getPosition(), vacancy.getCity());

            // Формируем письмо по шаблону и отправляем через Camel
            for (Subscriber subscriber : subscribers) {
                String body = buildEmailBody(subscriber, vacancy);
                String subject = "Новая вакансия: " + vacancy.getPosition() + " — " + vacancy.getCity();

                Map<String, Object> headers = new HashMap<>();
                headers.put("To", subscriber.getEmail());
                headers.put("From", "noreply@digitalfuture.ru");
                headers.put("Subject", subject);

                producerTemplate.sendBodyAndHeaders(
                        "smtp://localhost:1025?username=&password=",
                        body,
                        headers
                );
                sentCount++;
                log.info("Уведомление отправлено: {} -> {} ({})",
                        vacancy.getName(), subscriber.getEmail(), subscriber.getFullName());
            }

            // Помечаем вакансию как notified = true
            vacancy.setNotified(true);
            vacancyRepository.save(vacancy);
        }

        log.info("Рассылка завершена. Отправлено уведомлений: {}", sentCount);
    }

    /**
     * Формирование текста письма по шаблону
     */
    private String buildEmailBody(Subscriber subscriber, Vacancy vacancy) {
        return String.format(
                "Здравствуйте, %s!\n\n" +
                "Информируем вас о новой вакансии на должность «%s».\n" +
                "Наименование: «%s»\n" +
                "Описание: «%s»\n" +
                "Уровень зарплаты: «%d»\n" +
                "Требуемый опыт работы: «%s»\n\n" +
                "С уважением,\n" +
                "Цифровое Будущее\n" +
                "%s",
                subscriber.getFullName(),
                vacancy.getPosition(),
                vacancy.getName(),
                vacancy.getDescription() != null ? vacancy.getDescription() : "",
                vacancy.getSalaryLevel(),
                vacancy.getRequiredExperience(),
                LocalDate.now().format(DATE_FORMAT)
        );
    }
}