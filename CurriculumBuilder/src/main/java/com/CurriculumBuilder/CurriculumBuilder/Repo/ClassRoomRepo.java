package com.CurriculumBuilder.CurriculumBuilder.Repo;

import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRoomRepo extends JpaRepository<ClassRoom,Long> {
}
