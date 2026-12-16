package com.digitalfuture.vacancy.controller;

import com.digitalfuture.vacancy.dto.SubscriberRequest;
import com.digitalfuture.vacancy.entity.Subscriber;
import com.digitalfuture.vacancy.repository.SubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/subscriber")
@RequiredArgsConstructor
public class SubscriberController {

    private final SubscriberRepository subscriberRepository;

    /**
     * PUT /subscriber — добавление подписчика
     */
    @PutMapping
    public ResponseEntity<?> addSubscriber(@Valid @RequestBody SubscriberRequest request) {
        if (subscriberRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Подписчик с таким email уже существует");
        }

        Subscriber subscriber = new Subscriber();
        subscriber.setEmail(request.getEmail());
        subscriber.setFullName(request.getFullName());
        subscriber.setCity(request.getCity());
        subscriber.setInterestedPosition(request.getInterestedPosition());

        Subscriber saved = subscriberRepository.save(subscriber);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
