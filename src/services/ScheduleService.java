package services;

import model.academic.Course;
import model.academic.Lesson;
import model.academic.Schedule;
import storage.DataStore;

import java.util.ArrayList;
import java.util.List;

public class ScheduleService {
    private DataStore dataStore;

    public ScheduleService() {
        this.dataStore = DataStore.getInstance();
    }

    public Schedule createSchedule(String courseCode, String teacherLogin, int semester, int academicYear) {
        Course course = dataStore.findCourseByCode(courseCode);

        if (course == null) {
            return null;
        }

        Schedule schedule = new Schedule(courseCode, course.getTitle(), teacherLogin, semester, academicYear);

        for (Lesson lesson : course.getLessons()) {
            schedule.addLesson(lesson);
        }

        dataStore.addSchedule(schedule);
        return schedule;
    }

    public List<Schedule> getScheduleForTeacher(String teacherLogin) {
        List<Schedule> result = new ArrayList<>();

        for (Schedule schedule : dataStore.getSchedules()) {
            if (schedule.getTeacherLogin().equalsIgnoreCase(teacherLogin)) {
                result.add(schedule);
            }
        }

        return result;
    }

    public List<Schedule> getScheduleForCourse(String courseCode) {
        List<Schedule> result = new ArrayList<>();

        for (Schedule schedule : dataStore.getSchedules()) {
            if (schedule.getCourseCode().equalsIgnoreCase(courseCode)) {
                result.add(schedule);
            }
        }

        return result;
    }

    public List<Schedule> getAllSchedules() {
        return dataStore.getSchedules();
    }
}
