package util;

import interfaces.SortStrategy;
import model.research.ResearchPaper;

import java.util.List;

public class SortByCitations implements SortStrategy {
    @Override
    public void sort(List<ResearchPaper> papers) {
        papers.sort(new CitationComparator());
    }

    @Override
    public String getStrategyName() {
        return "By Citations (descending)";
    }
}
