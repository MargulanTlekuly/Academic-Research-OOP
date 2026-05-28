package model.academic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private String courseCode;
    private String courseTitle;
    private String teacherLogin;
    private List<Lesson> lessons;
    private int semester;
    private int academicYear;

    public Schedule() {
        lessons = new ArrayList<>();
    }

    public Schedule(String courseCode, String courseTitle, String teacherLogin, int semester, int academicYear) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.teacherLogin = teacherLogin;
        this.semester = semester;
        this.academicYear = academicYear;
        this.lessons = new ArrayList<>();
    }

    public void addLesson(Lesson lesson) {
        lessons.add(lesson);
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getTeacherLogin() {
        return teacherLogin;
    }

    public void setTeacherLogin(String teacherLogin) {
        this.teacherLogin = teacherLogin;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Schedule: ").append(courseTitle).append(" (").append(courseCode).append(")")
                .append(" | Teacher: ").append(teacherLogin)
                .append(" | Year: ").append(academicYear).append(" Sem: ").append(semester).append("\n");

        for (Lesson lesson : lessons) {
            builder.append("  ").append(lesson).append("\n");
        }

        return builder.toString();
    }
}
