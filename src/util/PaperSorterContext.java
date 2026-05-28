package util;

import interfaces.SortStrategy;
import model.research.ResearchPaper;

import java.util.List;

public class PaperSorterContext {
    private SortStrategy strategy;

    public PaperSorterContext(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void sort(List<ResearchPaper> papers) {
        strategy.sort(papers);
    }

    public String getStrategyName() {
        return strategy.getStrategyName();
    }
}
