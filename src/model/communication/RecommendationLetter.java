package model.communication;

import java.io.Serializable;

public class RecommendationLetter implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fromTeacherLogin;
    private String fromTeacherName;
    private String toStudentName;
    private String toStudentId;
    private String content;
    private String createdDate;
    private String purpose;

    public RecommendationLetter() {
    }

    public RecommendationLetter(String fromTeacherLogin, String fromTeacherName,
                                String toStudentName, String toStudentId,
                                String content, String createdDate, String purpose) {
        this.fromTeacherLogin = fromTeacherLogin;
        this.fromTeacherName = fromTeacherName;
        this.toStudentName = toStudentName;
        this.toStudentId = toStudentId;
        this.content = content;
        this.createdDate = createdDate;
        this.purpose = purpose;
    }

    public String getFromTeacherLogin() {
        return fromTeacherLogin;
    }

    public void setFromTeacherLogin(String fromTeacherLogin) {
        this.fromTeacherLogin = fromTeacherLogin;
    }

    public String getFromTeacherName() {
        return fromTeacherName;
    }

    public void setFromTeacherName(String fromTeacherName) {
        this.fromTeacherName = fromTeacherName;
    }

    public String getToStudentName() {
        return toStudentName;
    }

    public void setToStudentName(String toStudentName) {
        this.toStudentName = toStudentName;
    }

    public String getToStudentId() {
        return toStudentId;
    }

    public void setToStudentId(String toStudentId) {
        this.toStudentId = toStudentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    @Override
    public String toString() {
        return "=== RECOMMENDATION LETTER ===\n" +
                "From: " + fromTeacherName + "\n" +
                "To: " + toStudentName + " (ID: " + toStudentId + ")\n" +
                "Purpose: " + purpose + "\n" +
                "Date: " + createdDate + "\n" +
                "Content: " + content;
    }
}
