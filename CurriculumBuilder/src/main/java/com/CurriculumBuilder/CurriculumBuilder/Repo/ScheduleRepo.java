package com.CurriculumBuilder.CurriculumBuilder.Repo;

import com.CurriculumBuilder.CurriculumBuilder.Entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleRepo extends JpaRepository<Schedule, Long> {
}
