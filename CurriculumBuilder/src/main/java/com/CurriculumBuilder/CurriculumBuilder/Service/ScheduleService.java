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
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class ScheduleService {

    private final ScheduleRepo scheduleRepo;
    private final ScheduleMapper scheduleMapper;


    public ScheduleService(ScheduleRepo scheduleRepo, ScheduleMapper scheduleMapper) {
        this.scheduleRepo = scheduleRepo;
        this.scheduleMapper = scheduleMapper;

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

    public List<ScheduleDTO> generateSchedule(
            List<Teacher> teachers,
            List<ClassRoom> classRooms,
            List<Lesson> lessons,
            boolean saveToDb) {

        List<Schedule> schedules = new ArrayList<>();
        List<DayOfWeek> days = List.of(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY
        );

        Map<ClassRoom, Map<DayOfWeek, Set<LocalTime>>> classOccupied = new HashMap<>();
        Map<Teacher, Map<DayOfWeek, Set<LocalTime>>> teacherOccupied = new HashMap<>();
        Map<Teacher, Integer> teacherWeeklyHours = new HashMap<>();

        classRooms.forEach(cr -> classOccupied.put(cr, new HashMap<>()));
        teachers.forEach(t -> {
            teacherOccupied.put(t, new HashMap<>());
            teacherWeeklyHours.put(t, 0);
        });

        List<LocalTime> allHours = new ArrayList<>();
        for (int h = 8; h < 16; h++) allHours.add(LocalTime.of(h, 0));

        Random rand = new Random();

        for (Lesson lesson : lessons) {
            for (ClassRoom cr : lesson.getClasses()) {
                int remainingHours = lesson.getWeeklyHours();

                while (remainingHours > 0) {
                    boolean assigned = false;

                    List<DayOfWeek> shuffledDays = new ArrayList<>(days);
                    Collections.shuffle(shuffledDays);

                    for (DayOfWeek day : shuffledDays) {
                        List<Teacher> shuffledTeachers = new ArrayList<>(teachers);
                        Collections.shuffle(shuffledTeachers);

                        for (Teacher t : shuffledTeachers) {

                            // 1) Öğretmen bu dersi verebiliyor mu?
                            if (!t.getLessons().contains(lesson)) continue;

                            // 2) Hocanın o günki serbest saatleri (availability)
                            // 2) Hocanın o günkü uygun saatleri (availability DIŞINDAKİ zamanlar)
                            Set<LocalTime> free = new HashSet<>(allHours);


                            Set<LocalTime> availableHours = t.getAvailabilities().stream()
                                    .filter(a -> a.getDay() == day)
                                    .flatMap(a -> allHours.stream()
                                            .filter(hour -> !hour.isBefore(a.getStartTime()) && hour.isBefore(a.getEndTime())))
                                    .collect(Collectors.toSet());

                            free.removeAll(availableHours);

                            t.getDutySchedules().stream()
                                    .filter(d -> d.getDay() == day)
                                    .flatMap(d -> allHours.stream()
                                            .filter(hour -> !hour.isBefore(d.getStartTime()) && hour.isBefore(d.getEndTime())))
                                    .forEach(free::remove);

                            Set<LocalTime> tOccupied = teacherOccupied.get(t).getOrDefault(day, new HashSet<>());
                            Set<LocalTime> cOccupied = classOccupied.get(cr).getOrDefault(day, new HashSet<>());
                            free.removeAll(tOccupied);
                            free.removeAll(cOccupied);

                            if (free.isEmpty()) continue;

                            List<LocalTime> sortedHours = new ArrayList<>(free);
                            Collections.shuffle(sortedHours);

                            for (LocalTime start : sortedHours) {
                                int block = Math.min(lesson.getMaxConsecutiveHours(), remainingHours);

                                boolean canPlace = true;
                                for (int i = 0; i < block; i++) {
                                    if (!free.contains(start.plusHours(i))) {
                                        canPlace = false;
                                        break;
                                    }
                                }
                                if (!canPlace) continue;

                                // 5) Günlük / haftalık max saat kontrolü
                                int weekHours = teacherWeeklyHours.get(t);
                                int dayHours = tOccupied.size();
                                if (weekHours + block > t.getWeeklyMaxHours() || dayHours + block > t.getDailyMaxHours())
                                    continue;

                                // 6) Ders ataması
                                Schedule s = new Schedule();
                                s.setTeacher(t);
                                s.setClassRoom(cr);
                                s.setLesson(lesson);
                                s.setDay(day);
                                s.setStartTime(start);
                                s.setEndTime(start.plusHours(block));
                                s.setDuration(block);
                                schedules.add(s);

                                // 7) Tracker güncelle
                                for (int i = 0; i < block; i++) {
                                    tOccupied.add(start.plusHours(i));
                                    cOccupied.add(start.plusHours(i));
                                }
                                teacherOccupied.get(t).put(day, tOccupied);
                                classOccupied.get(cr).put(day, cOccupied);
                                teacherWeeklyHours.put(t, weekHours + block);

                                remainingHours -= block;
                                assigned = true;
                                break;
                            }

                            if (assigned) break;
                        }
                        if (assigned) break;
                    }

                    if (!assigned) break; // artık atanacak slot kalmadı
                }
            }
        }

        if (saveToDb) scheduleRepo.saveAll(schedules);

        return schedules.stream()
                .map(scheduleMapper::toDTO)
                .collect(Collectors.toList());
    }



}
