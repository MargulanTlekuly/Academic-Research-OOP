package model.users;

import enums.Language;
import exceptions.InvalidSupervisorException;
import model.research.ResearchPaper;
import model.research.ResearcherDecorator;

import java.util.ArrayList;
import java.util.List;

public class GraduateStudent extends Student {
    private static final long serialVersionUID = 1L;

    private String degreeType;
    private ResearcherDecorator supervisor;
    private String supervisorName;
    private List<ResearchPaper> diplomaProjects;

    public GraduateStudent() {
        super();
        this.diplomaProjects = new ArrayList<>();
    }

    public GraduateStudent(String login, String password, String name, Language language,
                           String studentId, int yearOfStudy, String major, int credits, int failedCoursesCount,
                           String degreeType, ResearcherDecorator supervisor, int publishedPapersCount)
            throws InvalidSupervisorException {
        super(login, password, name, language, studentId, yearOfStudy, major, credits, failedCoursesCount);
        this.degreeType = degreeType;
        this.diplomaProjects = new ArrayList<>();
        setSupervisor(supervisor);
    }

    public GraduateStudent(String login, String password, String name, Language language,
                           String studentId, int yearOfStudy, String major, int credits, int failedCoursesCount,
                           String degreeType, ResearcherDecorator supervisor)
            throws InvalidSupervisorException {
        this(login, password, name, language, studentId, yearOfStudy, major, credits, failedCoursesCount,
                degreeType, supervisor, 0);
    }

    public String getDegreeType() {
        return degreeType;
    }

    public void setDegreeType(String degreeType) {
        this.degreeType = degreeType;
    }

    public String getSupervisorName() {
        if (supervisor != null) {
            return supervisor.getResearcherName();
        }

        if (supervisorName != null) {
            return supervisorName;
        }

        return "Not assigned";
    }

    public ResearcherDecorator getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(ResearcherDecorator supervisor) throws InvalidSupervisorException {
        if (supervisor == null) {
            throw new InvalidSupervisorException("Supervisor cannot be null.");
        }

        if (supervisor.calculateHIndex() < 3) {
            throw new InvalidSupervisorException("Supervisor h-index must be at least 3.");
        }

        this.supervisor = supervisor;
        this.supervisorName = supervisor.getResearcherName();
    }

    public void addDiplomaProject(ResearchPaper paper) {
        if (paper != null) {
            diplomaProjects.add(paper);
        }
    }

    public List<ResearchPaper> getDiplomaProjects() {
        if (diplomaProjects == null) {
            diplomaProjects = new ArrayList<>();
        }

        return diplomaProjects;
    }

    @Override
    public String toString() {
        return "GraduateStudent: " +
                "id=" + getId() +
                ", name=" + getName() +
                ", studentId=" + getStudentId() +
                ", major=" + getMajor() +
                ", yearOfStudy=" + getYearOfStudy() +
                ", degreeType=" + degreeType +
                ", supervisorName=" + getSupervisorName() +
                ", diplomaProjects=" + getDiplomaProjects().size();
    }
}
