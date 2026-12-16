package com.digitalfuture.vacancy.repository;

import com.digitalfuture.vacancy.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {

    List<Subscriber> findByInterestedPositionAndCity(String interestedPosition, String city);

    boolean existsByEmail(String email);
}
