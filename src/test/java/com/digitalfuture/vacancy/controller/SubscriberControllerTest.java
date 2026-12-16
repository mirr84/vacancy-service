package com.digitalfuture.vacancy.controller;

import com.digitalfuture.vacancy.dto.SubscriberRequest;
import com.digitalfuture.vacancy.entity.Subscriber;
import com.digitalfuture.vacancy.repository.SubscriberRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubscriberController.class)
class SubscriberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubscriberRepository subscriberRepository;

    private SubscriberRequest validRequest() {
        SubscriberRequest r = new SubscriberRequest();
        r.setEmail("ivanov@example.com");
        r.setFullName("Иванов Иван Иванович");
        r.setCity("Москва");
        r.setInterestedPosition("Java Developer");
        return r;
    }

    private Subscriber savedSubscriber() {
        Subscriber s = new Subscriber();
        s.setId(1L);
        s.setEmail("ivanov@example.com");
        s.setFullName("Иванов Иван Иванович");
        s.setCity("Москва");
        s.setInterestedPosition("Java Developer");
        return s;
    }

    @Test
    void addSubscriber_returnsCreated() throws Exception {
        when(subscriberRepository.existsByEmail("ivanov@example.com")).thenReturn(false);
        when(subscriberRepository.save(any(Subscriber.class))).thenReturn(savedSubscriber());

        mockMvc.perform(put("/subscriber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ivanov@example.com"))
                .andExpect(jsonPath("$.fullName").value("Иванов Иван Иванович"));
    }

    @Test
    void addSubscriber_duplicateEmail_returnsConflict() throws Exception {
        when(subscriberRepository.existsByEmail("ivanov@example.com")).thenReturn(true);

        mockMvc.perform(put("/subscriber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isConflict());
    }

    @Test
    void addSubscriber_invalidEmail_returnsBadRequest() throws Exception {
        SubscriberRequest r = validRequest();
        r.setEmail("not-an-email");

        mockMvc.perform(put("/subscriber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addSubscriber_emptyFields_returnsBadRequest() throws Exception {
        SubscriberRequest r = new SubscriberRequest(); // пустой

        mockMvc.perform(put("/subscriber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isBadRequest());
    }
}