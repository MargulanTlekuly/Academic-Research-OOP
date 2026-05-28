package model.users;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StudentOrganization implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private Student head;
    private List<Student> members;

    public StudentOrganization() {
        members = new ArrayList<>();
    }

    public StudentOrganization(String name, String description) {
        this.name = name;
        this.description = description;
        this.members = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Student getHead() {
        return head;
    }

    public List<Student> getMembers() {
        return members;
    }

    public void setHead(Student student) {
        this.head = student;

        if (!members.contains(student)) {
            members.add(student);
        }
    }

    public void addMember(Student student) {
        if (student != null && !members.contains(student)) {
            members.add(student);
        }
    }

    public boolean removeMember(Student student) {
        return members.remove(student);
    }

    public boolean isMember(Student student) {
        return members.contains(student);
    }

    public boolean isHead(Student student) {
        return Objects.equals(head, student);
    }

    @Override
    public String toString() {
        return "StudentOrganization: name=" + name +
                ", head=" + (head != null ? head.getName() : "none") +
                ", members=" + members.size();
    }
}
