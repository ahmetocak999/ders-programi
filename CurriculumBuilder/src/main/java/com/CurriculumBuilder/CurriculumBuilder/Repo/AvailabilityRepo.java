package com.CurriculumBuilder.CurriculumBuilder.Repo;

import com.CurriculumBuilder.CurriculumBuilder.Entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvailabilityRepo extends JpaRepository<Availability,Long> {
    List<Availability> findByTeacherId(Long teacherId);

}
