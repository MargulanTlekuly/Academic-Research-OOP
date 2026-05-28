package services;

import model.academic.Course;
import model.communication.News;
import model.research.Journal;
import model.research.ResearchPaper;
import model.users.User;
import storage.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class SearchService {
    private final DataStore dataStore;

    public SearchService() {
        this.dataStore = DataStore.getInstance();
    }

    public List<Course> searchCoursesByKeyword(String keyword) {
        List<Course> result = new ArrayList<>();
        keyword = keyword.toLowerCase();

        for (Course course : dataStore.getCourses()) {
            if (course.getCourseCode().toLowerCase().contains(keyword)
                    || course.getTitle().toLowerCase().contains(keyword)
                    || course.getMajorFor().toLowerCase().contains(keyword)) {
                result.add(course);
            }
        }

        return result;
    }

    public List<News> searchNewsByKeyword(String keyword) {
        List<News> result = new ArrayList<>();
        keyword = keyword.toLowerCase();

        for (News news : dataStore.getNewsList()) {
            if (news.getTitle().toLowerCase().contains(keyword)
                    || news.getContent().toLowerCase().contains(keyword)
                    || news.getTopic().toLowerCase().contains(keyword)) {
                result.add(news);
            }
        }

        return result;
    }

    public List<ResearchPaper> searchResearchPapersByKeyword(String keyword) {
        List<ResearchPaper> result = new ArrayList<>();
        keyword = keyword.toLowerCase();

        for (Journal journal : dataStore.getJournals()) {
            for (ResearchPaper paper : journal.getPapers()) {
                if (paper.getTitle().toLowerCase().contains(keyword)
                        || paper.getAuthors().toLowerCase().contains(keyword)
                        || paper.getJournal().toLowerCase().contains(keyword)
                        || paper.getDoi().toLowerCase().contains(keyword)) {
                    result.add(paper);
                }
            }
        }

        return result;
    }

    public List<Course> searchCoursesByRegex(String pattern) {
        List<Course> result = new ArrayList<>();

        try {
            Pattern compiledPattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);

            for (Course course : dataStore.getCourses()) {
                if (compiledPattern.matcher(course.getCourseCode()).find()
                        || compiledPattern.matcher(course.getTitle()).find()
                        || compiledPattern.matcher(course.getMajorFor()).find()) {
                    result.add(course);
                }
            }
        } catch (PatternSyntaxException e) {
            System.out.println("Invalid regex pattern: " + e.getMessage());
        }

        return result;
    }

    public List<User> searchUsersByRegex(String pattern) {
        List<User> result = new ArrayList<>();

        try {
            Pattern compiledPattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);

            for (User user : dataStore.getUsers()) {
                if (compiledPattern.matcher(user.getName()).find()
                        || compiledPattern.matcher(user.getLogin()).find()) {
                    result.add(user);
                }
            }
        } catch (PatternSyntaxException e) {
            System.out.println("Invalid regex pattern: " + e.getMessage());
        }

        return result;
    }

    public List<ResearchPaper> searchPapersByRegex(String pattern) {
        List<ResearchPaper> result = new ArrayList<>();

        try {
            Pattern compiledPattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);

            for (Journal journal : dataStore.getJournals()) {
                for (ResearchPaper paper : journal.getPapers()) {
                    if (compiledPattern.matcher(paper.getTitle()).find()
                            || compiledPattern.matcher(paper.getAuthors()).find()
                            || compiledPattern.matcher(paper.getDoi()).find()) {
                        result.add(paper);
                    }
                }
            }
        } catch (PatternSyntaxException e) {
            System.out.println("Invalid regex pattern: " + e.getMessage());
        }

        return result;
    }
}
