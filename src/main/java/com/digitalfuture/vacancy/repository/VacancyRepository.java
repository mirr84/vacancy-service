package com.digitalfuture.vacancy.repository;

import com.digitalfuture.vacancy.entity.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {

    @Query("SELECT v FROM Vacancy v WHERE " +
           "(:name IS NULL OR LOWER(v.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:position IS NULL OR LOWER(v.position) LIKE LOWER(CONCAT('%', :position, '%'))) AND " +
           "(:city IS NULL OR LOWER(v.city) LIKE LOWER(CONCAT('%', :city, '%')))")
    List<Vacancy> search(@Param("name") String name,
                         @Param("position") String position,
                         @Param("city") String city);

    List<Vacancy> findByNotifiedFalse();
}