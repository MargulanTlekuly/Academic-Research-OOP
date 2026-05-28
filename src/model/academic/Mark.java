package model.academic;

import java.io.Serializable;

public class Mark implements Serializable {
    private static final long serialVersionUID = 1L;

    private double firstAttestation;
    private double secondAttestation;
    private double finalExam;

    public Mark() {
    }

    public Mark(double firstAttestation, double secondAttestation, double finalExam) {
        this.firstAttestation = firstAttestation;
        this.secondAttestation = secondAttestation;
        this.finalExam = finalExam;
    }

    public double getFirstAttestation() {
        return firstAttestation;
    }

    public void setFirstAttestation(double firstAttestation) {
        this.firstAttestation = firstAttestation;
    }

    public double getSecondAttestation() {
        return secondAttestation;
    }

    public void setSecondAttestation(double secondAttestation) {
        this.secondAttestation = secondAttestation;
    }

    public double getFinalExam() {
        return finalExam;
    }

    public void setFinalExam(double finalExam) {
        this.finalExam = finalExam;
    }

    public double calculateTotal() {
        return firstAttestation + secondAttestation + finalExam;
    }

    public String getGrade() {
        double total = calculateTotal();

        if (total >= 95) {
            return "A";
        } else if (total >= 90) {
            return "A-";
        } else if (total >= 85) {
            return "B+";
        } else if (total >= 80) {
            return "B";
        } else if (total >= 75) {
            return "B-";
        } else if (total >= 70) {
            return "C+";
        } else if (total >= 65) {
            return "C";
        } else if (total >= 60) {
            return "C-";
        } else if (total >= 55) {
            return "D+";
        } else if (total >= 50) {
            return "D";
        } else {
            return "F";
        }
    }

    @Override
    public String toString() {
        return "Mark: firstAttestation=" + firstAttestation +
                ", secondAttestation=" + secondAttestation +
                ", finalExam=" + finalExam +
                ", total=" + calculateTotal() +
                ", grade=" + getGrade();
    }
}
