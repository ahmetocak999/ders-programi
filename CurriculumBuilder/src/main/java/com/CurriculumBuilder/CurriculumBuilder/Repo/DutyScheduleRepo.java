package com.CurriculumBuilder.CurriculumBuilder.Repo;

import com.CurriculumBuilder.CurriculumBuilder.Entity.DayOfWeek;
import com.CurriculumBuilder.CurriculumBuilder.Entity.DutySchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface DutyScheduleRepo extends JpaRepository<DutySchedule, Long> {

    List<DutySchedule> findByTeacherId(Long teacherId);

    List<DutySchedule> findByDay(DayOfWeek day);
}

