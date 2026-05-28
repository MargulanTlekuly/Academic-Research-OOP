package interfaces;

import model.research.ResearchPaper;

import java.util.List;

public interface SortStrategy {
    void sort(List<ResearchPaper> papers);

    String getStrategyName();
}
