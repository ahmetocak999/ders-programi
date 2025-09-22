package com.CurriculumBuilder.CurriculumBuilder.Repo;

import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepo extends JpaRepository<Lesson,Long> {
}
