package util;

import interfaces.SortStrategy;
import model.research.ResearchPaper;

import java.util.List;

public class SortByDate implements SortStrategy {
    @Override
    public void sort(List<ResearchPaper> papers) {
        papers.sort(new DateComparator());
    }

    @Override
    public String getStrategyName() {
        return "By Date";
    }
}
