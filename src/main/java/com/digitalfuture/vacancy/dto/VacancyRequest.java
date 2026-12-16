package com.digitalfuture.vacancy.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class VacancyRequest {

    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String position;

    @NotNull
    private Integer salaryLevel;

    @NotBlank
    private String requiredExperience;

    @NotBlank
    private String city;
}
