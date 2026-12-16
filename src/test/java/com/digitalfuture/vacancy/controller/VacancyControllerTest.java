package com.digitalfuture.vacancy.controller;

import com.digitalfuture.vacancy.dto.VacancyRequest;
import com.digitalfuture.vacancy.entity.Vacancy;
import com.digitalfuture.vacancy.repository.VacancyRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VacancyController.class)
class VacancyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VacancyRepository vacancyRepository;

    private Vacancy sampleVacancy() {
        Vacancy v = new Vacancy();
        v.setId(1L);
        v.setName("Java Developer");
        v.setDescription("Backend");
        v.setPosition("Java Developer");
        v.setSalaryLevel(150000);
        v.setRequiredExperience("3-5 лет");
        v.setCity("Москва");
        v.setNotified(false);
        return v;
    }

    @Test
    void createVacancy_returnsCreated() throws Exception {
        VacancyRequest request = new VacancyRequest();
        request.setName("Java Developer");
        request.setDescription("Backend");
        request.setPosition("Java Developer");
        request.setSalaryLevel(150000);
        request.setRequiredExperience("3-5 лет");
        request.setCity("Москва");

        when(vacancyRepository.save(any(Vacancy.class))).thenReturn(sampleVacancy());

        mockMvc.perform(put("/vacancy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Java Developer"))
                .andExpect(jsonPath("$.city").value("Москва"));
    }

    @Test
    void createVacancy_withInvalidBody_returnsBadRequest() throws Exception {
        VacancyRequest request = new VacancyRequest(); // все поля пустые

        mockMvc.perform(put("/vacancy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getVacancies_withoutFilters_returnsAll() throws Exception {
        when(vacancyRepository.search(null, null, null)).thenReturn(List.of(sampleVacancy()));

        mockMvc.perform(get("/vacancy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Java Developer"));
    }

    @Test
    void getVacancies_withFilters_passesParamsToRepository() throws Exception {
        when(vacancyRepository.search("Java", "Developer", "Москва"))
                .thenReturn(List.of(sampleVacancy()));

        mockMvc.perform(get("/vacancy")
                        .param("name", "Java")
                        .param("position", "Developer")
                        .param("city", "Москва"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].city").value("Москва"));
    }
}
