package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.*;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.ScheduleMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ClassRoomRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.LessonRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ScheduleRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@Service
public class ScheduleService {

    private final ScheduleRepo scheduleRepo;
    private final ScheduleMapper scheduleMapper;
    private final TeacherRepo teacherRepo;
    private final ClassRoomRepo classRoomRepo;
    private final LessonRepo lessonRepo;

    public ScheduleService(ScheduleRepo scheduleRepo, ScheduleMapper scheduleMapper, TeacherRepo teacherRepo, ClassRoomRepo classRoomRepo, LessonRepo lessonRepo) {
        this.scheduleRepo = scheduleRepo;
        this.scheduleMapper = scheduleMapper;
        this.teacherRepo = teacherRepo;
        this.classRoomRepo = classRoomRepo;
        this.lessonRepo = lessonRepo;
    }

    public List<ScheduleDTO> getAllSchedules() {
        return scheduleRepo.findAll().stream()
                .map(scheduleMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ScheduleDTO createManualSchedule(ScheduleDTO dto) {
        Schedule schedule = ScheduleMapper.toEntity(dto);
        Schedule saved = scheduleRepo.save(schedule);
        return scheduleMapper.toDTO(saved);
    }

    public void deleteSchedule(Long id) {
        scheduleRepo.deleteById(id);
    }

    public List<ScheduleDTO> generateSchedule(boolean saveToDb) {
        List<Teacher> teachers = teacherRepo.findAll();
        List<ClassRoom> classRooms = classRoomRepo.findAll();
        List<Lesson> lessons = lessonRepo.findAll();

        List<Schedule> schedules = new ArrayList<>();
        List<DayOfWeek> days = List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

        Map<ClassRoom, Map<DayOfWeek, Integer>> classDailyCount = new HashMap<>();
        Map<Teacher, Map<DayOfWeek, Set<Integer>>> teacherOccupiedHours = new HashMap<>();
        Map<Teacher, Integer> teacherWeeklyCount = new HashMap<>();

        classRooms.forEach(cr -> classDailyCount.put(cr, new HashMap<>()));
        teachers.forEach(t -> {
            teacherOccupiedHours.put(t, new HashMap<>());
            teacherWeeklyCount.put(t, 0);
        });

        for (Lesson lesson : lessons) {
            for (ClassRoom cr : lesson.getClasses()) {
                int remainingHours = lesson.getWeeklyHours();

                outer:
                for (DayOfWeek day : days) {
                    int classDayLessons = classDailyCount.get(cr).getOrDefault(day, 0);
                    if (classDayLessons >= 2) continue;

                    for (Teacher t : teachers) {
                        if (!t.getLessons().contains(lesson) || !t.getClasses().contains(cr)) continue;

                        Set<Integer> occupied = teacherOccupiedHours.get(t)
                                .getOrDefault(day, new HashSet<>());

                        Set<Integer> availableHours = t.getAvailabilities().stream()
                                .filter(a -> a.getDay() == day)
                                .flatMap(a -> IntStream.range(a.getStartTime().getHour(), a.getEndTime().getHour()).boxed())
                                .collect(Collectors.toSet());

                        Set<Integer> dutyHours = t.getDutySchedules().stream()
                                .filter(d -> d.getDay() == day)
                                .flatMap(d -> IntStream.range(d.getStartTime().getHour(), d.getEndTime().getHour()).boxed())
                                .collect(Collectors.toSet());
                        availableHours.removeAll(dutyHours);


                        availableHours.removeAll(occupied);


                        Set<Integer> classBreaks = cr.getBreaks().stream()
                                .map(LocalTime::getHour)
                                .collect(Collectors.toSet());
                        availableHours.removeAll(classBreaks);

                        if (availableHours.isEmpty()) continue;

                        int duration = Math.min(lesson.getMaxConsecutiveHours(), remainingHours);


                        int dailyHours = occupied.size();
                        int weeklyHours = teacherWeeklyCount.get(t);
                        if (dailyHours + duration > t.getDailyMaxHours() || weeklyHours + duration > t.getWeeklyMaxHours())
                            continue;

                        // Ata
                        int hour = availableHours.iterator().next();
                        Schedule s = new Schedule();
                        s.setClassRoom(cr);
                        s.setLesson(lesson);
                        s.setTeacher(t);
                        s.setDay(day);
                        s.setStartTime(LocalTime.of(hour, 0));
                        s.setEndTime(s.getStartTime().plusHours(duration));
                        s.setDuration(duration);

                        schedules.add(s);

                        // Tracker’ları güncelle
                        classDailyCount.get(cr).put(day, classDayLessons + 1);
                        occupied.addAll(IntStream.range(hour, hour + duration).boxed().collect(Collectors.toSet()));
                        teacherOccupiedHours.get(t).put(day, occupied);
                        teacherWeeklyCount.put(t, weeklyHours + duration);

                        remainingHours -= duration;
                        if (remainingHours <= 0) break outer;
                    }
                }
            }
        }

        if (saveToDb) {
            scheduleRepo.saveAll(schedules);
        }

        return schedules.stream()
                .map(scheduleMapper::toDTO)
                .collect(Collectors.toList());
    }




}
