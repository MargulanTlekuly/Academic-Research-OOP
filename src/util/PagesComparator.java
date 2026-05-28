package util;

import model.research.ResearchPaper;

import java.util.Comparator;

public class PagesComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return Integer.compare(p1.getPages(), p2.getPages());
    }
}
