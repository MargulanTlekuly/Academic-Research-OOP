package util;

import model.research.ResearchPaper;

import java.util.Comparator;

public class DateComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return safeString(p1.getPublicationDate()).compareTo(safeString(p2.getPublicationDate()));
    }

    private String safeString(String value) {
        if (value == null) return "";
        return value;
    }
}
