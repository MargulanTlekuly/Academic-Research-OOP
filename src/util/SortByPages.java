package util;

import interfaces.SortStrategy;
import model.research.ResearchPaper;

import java.util.List;

public class SortByPages implements SortStrategy {
    @Override
    public void sort(List<ResearchPaper> papers) {
        papers.sort(new PagesComparator());
    }

    @Override
    public String getStrategyName() {
        return "By Pages";
    }
}
