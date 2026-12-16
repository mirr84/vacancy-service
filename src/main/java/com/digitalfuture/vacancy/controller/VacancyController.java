package com.digitalfuture.vacancy.controller;

import com.digitalfuture.vacancy.dto.VacancyRequest;
import com.digitalfuture.vacancy.entity.Vacancy;
import com.digitalfuture.vacancy.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/vacancy")
@RequiredArgsConstructor
public class VacancyController {

    private final VacancyRepository vacancyRepository;

    /**
     * PUT /vacancy — создание новой вакансии
     */
    @PutMapping
    public ResponseEntity<Vacancy> createVacancy(@Valid @RequestBody VacancyRequest request) {
        Vacancy vacancy = new Vacancy();
        vacancy.setName(request.getName());
        vacancy.setDescription(request.getDescription());
        vacancy.setPosition(request.getPosition());
        vacancy.setSalaryLevel(request.getSalaryLevel());
        vacancy.setRequiredExperience(request.getRequiredExperience());
        vacancy.setCity(request.getCity());
        vacancy.setNotified(false);

        Vacancy saved = vacancyRepository.save(vacancy);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * GET /vacancy — список вакансий с необязательными фильтрами
     * Параметры: name, position, city
     */
    @GetMapping
    public List<Vacancy> getVacancies(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String city) {
        return vacancyRepository.search(name, position, city);
    }
}