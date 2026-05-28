package services;

import enums.CitationFormat;
import enums.CourseStatus;
import enums.Language;
import enums.ManagerType;
import enums.TeacherPosition;
import enums.UrgencyLevel;
import exceptions.AuthenticationFailedException;
import exceptions.CreditLimitExceededException;
import exceptions.InvalidSupervisorException;
import exceptions.MaxFailsExceededException;
import interfaces.MenuCommand;
import model.academic.AttendanceRecord;
import model.academic.Course;
import model.academic.Mark;
import model.academic.Registration;
import model.academic.Transcript;
import model.communication.Comment;
import model.communication.Message;
import model.communication.News;
import model.communication.RecommendationLetter;
import model.requests.Request;
import model.research.ResearcherDecorator;
import model.users.Admin;
import model.users.Employee;
import model.users.GraduateStudent;
import model.users.Manager;
import model.users.Student;
import model.users.StudentOrganization;
import model.users.Teacher;
import model.users.TechSupportSpecialist;
import model.users.User;
import storage.DataStore;
import storage.LogEntry;
import util.LanguageManager;
import util.MenuActionCommand;
import util.PaperSorterContext;
import util.SortByCitations;
import util.SortByDate;
import util.SortByPages;
import util.UserFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

public class ConsoleMenuService {
    private final AuthService authService;
    private final RegistrationService registrationService;
    private final MarkService markService;
    private final RequestService requestService;
    private final NewsService newsService;
    private final ResearchService researchService;
    private final AttendanceService attendanceService;
    private final RatingService ratingService;
    private final SearchService searchService;
    private final ScheduleService scheduleService;
    private final DataStore dataStore;
    private final Scanner scanner;

    public ConsoleMenuService() {
        this.authService = new AuthService();
        this.registrationService = new RegistrationService();
        this.markService = new MarkService();
        this.requestService = new RequestService();
        this.newsService = new NewsService();
        this.researchService = new ResearchService();
        this.attendanceService = new AttendanceService();
        this.ratingService = new RatingService();
        this.searchService = new SearchService();
        this.scheduleService = new ScheduleService();
        this.dataStore = DataStore.getInstance();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("Select language / Тілді таңдаңыз / Выберите язык:");
        System.out.println("1. English");
        System.out.println("2. Қазақша");
        System.out.println("3. Русский");
        System.out.print("Choice: ");
        String langChoice = readLine();

        switch (langChoice) {
            case "2":
                LanguageManager.setLanguage(Language.KZ);
                break;
            case "3":
                LanguageManager.setLanguage(Language.RU);
                break;
            default:
                LanguageManager.setLanguage(Language.EN);
                break;
        }

        boolean[] running = {true};
        Map<String, MenuCommand> mainMenuCommands = new HashMap<>();
        mainMenuCommands.put("1", new MenuActionCommand("Login", this::handleLogin));
        mainMenuCommands.put("2", new MenuActionCommand("Search", this::openSearchMenu));
        mainMenuCommands.put("0", new MenuActionCommand("Exit", () -> {
            running[0] = false;
            System.out.println("System stopped.");
        }));

        while (running[0]) {
            printMainMenu();
            if (!scanner.hasNextLine()) {
                running[0] = false;
                break;
            }
            String choice = readLine();
            MenuCommand command = mainMenuCommands.get(choice);

            if (command != null) {
                command.execute();
            } else {
                System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private String readLine() {
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }

        return "";
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println(LanguageManager.get("menu.main.title"));
        System.out.println(LanguageManager.get("menu.main.login"));
        System.out.println(LanguageManager.get("menu.main.search"));
        System.out.println(LanguageManager.get("menu.main.exit"));
        System.out.print(LanguageManager.get("menu.choose"));
    }

    private void handleLogin() {
        try {
            System.out.print(LanguageManager.get("login.enter"));
            String login = readLine();

            System.out.print(LanguageManager.get("login.password"));
            String password = readLine();

            User user = authService.authenticate(login, password);

            System.out.println(LanguageManager.get("login.success"));
            System.out.println(LanguageManager.get("login.welcome") + user.getName());

            openRoleMenu(user);

        } catch (AuthenticationFailedException e) {
            System.out.println(LanguageManager.get("login.invalid"));
        }
    }

    private void openRoleMenu(User user) {
        if (user instanceof Student) {
            openStudentMenu((Student) user);
        } else if (user instanceof Teacher) {
            openTeacherMenu((Teacher) user);
        } else if (user instanceof Manager) {
            openManagerMenu((Manager) user);
        } else if (user instanceof Admin) {
            openAdminMenu((Admin) user);
        } else if (user instanceof TechSupportSpecialist) {
            openTechSupportMenu((TechSupportSpecialist) user);
        } else {
            System.out.println("No menu available for this user role.");
        }
    }

    private void openStudentMenu(Student student) {
        boolean inMenu = true;

        while (inMenu) {
            ResearcherDecorator researcher = dataStore.findResearcherByUserLogin(student.getLogin());

            System.out.println();
            System.out.println(LanguageManager.get("menu.student.title"));
            System.out.println("1. View profile");
            System.out.println("2. View transcript");
            System.out.println("3. Register for course");
            System.out.println("4. View all courses");
            System.out.println("5. View news");
            System.out.println("6. Rate teacher");
            if (researcher != null) {
                System.out.println("7. View journals");
                System.out.println("8. View research projects");
                System.out.println("9. View all papers");
                System.out.println("10. View my research profile");
            }
            System.out.println("11. View teacher of course");
            System.out.println("12. Student organizations");
            System.out.println("13. View recommendation letters");
            System.out.println(LanguageManager.get("menu.logout"));
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    System.out.println(student);
                    break;
                case "2":
                    Transcript transcript = dataStore.getTranscript(student.getStudentId());
                    if (transcript == null) {
                        System.out.println("Transcript is empty.");
                    } else {
                        System.out.println(transcript);
                    }
                    break;
                case "3":
                    registerStudentForCourse(student);
                    break;
                case "4":
                    printAllCourses();
                    break;
                case "5":
                    viewAllNews();
                    break;
                case "6":
                    rateTeacher();
                    break;
                case "7":
                    if (researcher != null) {
                        viewJournals();
                    } else {
                        System.out.println(LanguageManager.get("msg.invalid.option"));
                    }
                    break;
                case "8":
                    if (researcher != null) {
                        viewResearchProjects();
                    } else {
                        System.out.println(LanguageManager.get("msg.invalid.option"));
                    }
                    break;
                case "9":
                    if (researcher != null) {
                        viewAllResearchPapers();
                    } else {
                        System.out.println(LanguageManager.get("msg.invalid.option"));
                    }
                    break;
                case "10":
                    if (researcher != null) {
                        viewMyResearchProfile(researcher);
                    } else {
                        System.out.println(LanguageManager.get("msg.invalid.option"));
                    }
                    break;
                case "11":
                    viewTeacherOfCourse();
                    break;
                case "12":
                    manageStudentOrganizations(student);
                    break;
                case "13":
                    viewMyRecommendationLetters(student);
                    break;
                case "0":
                    inMenu = false;
                    System.out.println(LanguageManager.get("msg.logged.out"));
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void openTeacherMenu(Teacher teacher) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(LanguageManager.get("menu.teacher.title"));
            System.out.println("1. View profile");
            System.out.println("2. Put marks");
            System.out.println("3. View all courses");
            System.out.println("4. View journals");
            System.out.println("5. View research projects");
            System.out.println("6. View all papers");
            System.out.println("7. Create request");
            System.out.println("8. Mark attendance");
            System.out.println("9. View attendance records");
            System.out.println("10. Send complaint");
            System.out.println("11. Send message");
            System.out.println("12. View my messages");
            System.out.println("13. View assigned courses");
            System.out.println("14. View my research profile");
            System.out.println("15. View my students");
            System.out.println("16. View mark report");
            System.out.println("17. Write recommendation letter");
            System.out.println("18. View my schedule");
            System.out.println(LanguageManager.get("menu.logout"));
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    System.out.println(teacher);
                    break;
                case "2":
                    putMarks();
                    break;
                case "3":
                    printAllCourses();
                    break;
                case "4":
                    viewJournals();
                    break;
                case "5":
                    viewResearchProjects();
                    break;
                case "6":
                    viewAllResearchPapers();
                    break;
                case "7":
                    createRequest(teacher.getLogin());
                    break;
                case "8":
                    markAttendance();
                    break;
                case "9":
                    viewAttendanceRecords();
                    break;
                case "10":
                    createTeacherComplaint(teacher);
                    break;
                case "11":
                    sendMessage(teacher);
                    break;
                case "12":
                    viewMyMessages(teacher);
                    break;
                case "13":
                    viewAssignedCourses(teacher);
                    break;
                case "14":
                    viewResearchProfileForUser(teacher);
                    break;
                case "15":
                    viewStudentsForTeacher(teacher);
                    break;
                case "16":
                    viewTeacherMarkReport(teacher);
                    break;
                case "17":
                    writeRecommendationLetter(teacher);
                    break;
                case "18":
                    List<model.academic.Schedule> teacherSchedules =
                            scheduleService.getScheduleForTeacher(teacher.getLogin());

                    if (teacherSchedules.isEmpty()) {
                        System.out.println("No schedules found.");
                    } else {
                        teacherSchedules.forEach(System.out::println);
                    }
                    break;
                case "0":
                    inMenu = false;
                    System.out.println(LanguageManager.get("msg.logged.out"));
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void openManagerMenu(Manager manager) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(LanguageManager.get("menu.manager.title"));
            System.out.println("1. View profile");
            System.out.println("2. Approve registration");
            System.out.println("3. Create news");
            System.out.println("4. View all registrations");
            System.out.println("5. Publish paper to journal");
            System.out.println("6. Add paper to research project");
            System.out.println("7. View news");
            System.out.println("8. Create pinned research news");
            System.out.println("9. Announce top cited researcher");
            System.out.println("10. Send message");
            System.out.println("11. View my messages");
            System.out.println("12. Assign teacher to course");
            System.out.println("13. View statistical report");
            System.out.println("14. View students sorted");
            System.out.println("15. View all requests");
            System.out.println("16. Manage schedule");
            System.out.println(LanguageManager.get("menu.logout"));
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    System.out.println(manager);
                    break;
                case "2":
                    approveRegistration();
                    break;
                case "3":
                    createNews();
                    break;
                case "4":
                    printAllRegistrations();
                    break;
                case "5":
                    publishPaperToJournal();
                    break;
                case "6":
                    addPaperToProject();
                    break;
                case "7":
                    viewAllNews();
                    break;
                case "8":
                    createPinnedResearchNews();
                    break;
                case "9":
                    announceTopCitedResearcher();
                    break;
                case "10":
                    sendMessage(manager);
                    break;
                case "11":
                    viewMyMessages(manager);
                    break;
                case "12":
                    assignTeacherToCourse();
                    break;
                case "13":
                    viewManagerStatisticalReport();
                    break;
                case "14":
                    viewStudentsSorted();
                    break;
                case "15":
                    viewAllRequestsForManager();
                    break;
                case "16":
                    manageSchedule();
                    break;
                case "0":
                    inMenu = false;
                    System.out.println(LanguageManager.get("msg.logged.out"));
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void openAdminMenu(Admin admin) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(LanguageManager.get("menu.admin.title"));
            System.out.println("1. View profile");
            System.out.println("2. View logs");
            System.out.println("3. View users");
            System.out.println("4. View news");
            System.out.println("5. Add user");
            System.out.println("6. Remove user");
            System.out.println("7. Update user");
            System.out.println("8. Send message");
            System.out.println("9. View my messages");
            System.out.println(LanguageManager.get("menu.logout"));
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    System.out.println(admin);
                    break;
                case "2":
                    if (dataStore.getLogs().isEmpty()) {
                        System.out.println("No logs found.");
                    } else {
                        dataStore.getLogs().forEach(System.out::println);
                    }
                    break;
                case "3":
                    dataStore.getUsers().forEach(System.out::println);
                    break;
                case "4":
                    viewAllNews();
                    break;
                case "5":
                    addUserAsAdmin(admin);
                    break;
                case "6":
                    removeUserAsAdmin(admin);
                    break;
                case "7":
                    updateUserAsAdmin(admin);
                    break;
                case "8":
                    sendMessage(admin);
                    break;
                case "9":
                    viewMyMessages(admin);
                    break;
                case "0":
                    inMenu = false;
                    System.out.println(LanguageManager.get("msg.logged.out"));
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void addUserAsAdmin(Admin admin) {
        System.out.println("Choose user type:");
        System.out.println("1. User");
        System.out.println("2. Student");
        System.out.println("3. Graduate student");
        System.out.println("5. Teacher");
        System.out.println("6. Manager");
        System.out.println("7. Admin");
        System.out.println("8. Tech support specialist");
        System.out.print("Your choice: ");
        String userType = readLine();

        System.out.print("Enter login: ");
        String login = readLine();

        if (dataStore.findUserByLogin(login) != null) {
            System.out.println("User with this login already exists.");
            return;
        }

        System.out.print("Enter password: ");
        String password = readLine();

        System.out.print("Enter name: ");
        String name = readLine();

        Language language = readLanguage();
        User newUser;

        switch (userType) {
            case "1":
                newUser = UserFactory.createUser(login, password, name, language);
                break;
            case "2":
                newUser = createStudentWithFactory(login, password, name, language);
                break;
            case "3":
                newUser = createGraduateStudentWithFactory(login, password, name, language);
                if (newUser == null) {
                    return;
                }
                break;
            case "5":
                newUser = createTeacherWithFactory(login, password, name, language);
                break;
            case "6":
                newUser = createManagerWithFactory(login, password, name, language);
                break;
            case "7":
                newUser = createAdminWithFactory(login, password, name, language);
                break;
            case "8":
                newUser = createTechSupportWithFactory(login, password, name, language);
                break;
            default:
                System.out.println("Invalid user type.");
                return;
        }

        dataStore.addUser(newUser);
        addResearcherDecoratorIfNeeded(newUser);
        addAdminLog("Added user " + login, admin);
        System.out.println("User added: " + newUser);
    }

    private void addResearcherDecoratorIfNeeded(User user) {
        if (user instanceof Teacher || user instanceof GraduateStudent) {
            dataStore.addResearcherDecorator(new ResearcherDecorator(user));
        }
    }

    private User createStudentWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter student ID: ");
        String studentId = readLine();

        System.out.print("Enter year of study: ");
        int yearOfStudy = Integer.parseInt(readLine());

        System.out.print("Enter major: ");
        String major = readLine();

        System.out.print("Enter credits: ");
        int credits = Integer.parseInt(readLine());

        System.out.print("Enter failed courses count: ");
        int failedCoursesCount = Integer.parseInt(readLine());

        return UserFactory.createStudent(login, password, name, language,
                studentId, yearOfStudy, major, credits, failedCoursesCount);
    }

    private User createGraduateStudentWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter student ID: ");
        String studentId = readLine();

        System.out.print("Enter year of study: ");
        int yearOfStudy = Integer.parseInt(readLine());

        System.out.print("Enter major: ");
        String major = readLine();

        System.out.print("Enter credits: ");
        int credits = Integer.parseInt(readLine());

        System.out.print("Enter failed courses count: ");
        int failedCoursesCount = Integer.parseInt(readLine());

        System.out.print("Enter degree type: ");
        String degreeType = readLine();

        System.out.print("Enter supervisor login: ");
        String supervisorLogin = readLine();

        ResearcherDecorator supervisor = dataStore.findResearcherByUserLogin(supervisorLogin);

        if (supervisor == null) {
            System.out.println("Supervisor must be a researcher.");
            return null;
        }

        System.out.print("Enter published papers count: ");
        int publishedPapersCount = Integer.parseInt(readLine());

        try {
            return UserFactory.createGraduateStudent(login, password, name, language,
                    studentId, yearOfStudy, major, credits, failedCoursesCount,
                    degreeType, supervisor, publishedPapersCount);
        } catch (InvalidSupervisorException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    private User createTeacherWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter employee ID: ");
        String employeeId = readLine();

        System.out.print("Enter department: ");
        String department = readLine();

        System.out.print("Enter salary: ");
        double salary = Double.parseDouble(readLine());

        TeacherPosition position = readTeacherPosition();

        System.out.print("Enter rating: ");
        double rating = Double.parseDouble(readLine());

        return UserFactory.createTeacher(login, password, name, language,
                employeeId, department, salary, position, rating);
    }

    private User createManagerWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter employee ID: ");
        String employeeId = readLine();

        System.out.print("Enter department: ");
        String department = readLine();

        System.out.print("Enter salary: ");
        double salary = Double.parseDouble(readLine());

        ManagerType managerType = readManagerType();

        return UserFactory.createManager(login, password, name, language,
                employeeId, department, salary, managerType);
    }

    private User createAdminWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter employee ID: ");
        String employeeId = readLine();

        System.out.print("Enter department: ");
        String department = readLine();

        System.out.print("Enter salary: ");
        double salary = Double.parseDouble(readLine());

        return UserFactory.createAdmin(login, password, name, language,
                employeeId, department, salary);
    }

    private User createTechSupportWithFactory(String login, String password, String name, Language language) {
        System.out.print("Enter employee ID: ");
        String employeeId = readLine();

        System.out.print("Enter department: ");
        String department = readLine();

        System.out.print("Enter salary: ");
        double salary = Double.parseDouble(readLine());

        System.out.print("Enter specialization: ");
        String specialization = readLine();

        return UserFactory.createTechSupportSpecialist(login, password, name, language,
                employeeId, department, salary, specialization);
    }

    private void removeUserAsAdmin(Admin admin) {
        System.out.print("Enter login of user to remove: ");
        String login = readLine();

        User user = dataStore.findUserByLogin(login);

        if (user == null) {
            System.out.println("User not found.");
            return;
        }

        if (user.equals(admin)) {
            System.out.println("Admin cannot remove own account.");
            return;
        }

        if (dataStore.removeUser(user)) {
            addAdminLog("Removed user " + login, admin);
            System.out.println("User removed.");
        } else {
            System.out.println("User could not be removed.");
        }
    }

    private void updateUserAsAdmin(Admin admin) {
        System.out.print("Enter login of user to update: ");
        String oldLogin = readLine();

        User user = dataStore.findUserByLogin(oldLogin);

        if (user == null) {
            System.out.println("User not found.");
            return;
        }

        System.out.print("Enter new login or press Enter to keep current: ");
        String newLogin = readLine();

        if (!newLogin.isEmpty() && !newLogin.equalsIgnoreCase(oldLogin)) {
            if (dataStore.findUserByLogin(newLogin) != null) {
                System.out.println("User with this login already exists.");
                return;
            }
            user.setLogin(newLogin);
        }

        System.out.print("Enter new password or press Enter to keep current: ");
        String newPassword = readLine();
        if (!newPassword.isEmpty()) {
            user.setPassword(newPassword);
        }

        System.out.print("Enter new name or press Enter to keep current: ");
        String newName = readLine();
        if (!newName.isEmpty()) {
            user.setName(newName);
        }

        System.out.print("Change language? (yes/no): ");
        String changeLanguage = readLine();
        if (changeLanguage.equalsIgnoreCase("yes")) {
            user.setLanguage(readLanguage());
        }

        addAdminLog("Updated user " + oldLogin, admin);
        System.out.println("User updated: " + user);
    }

    private Language readLanguage() {
        System.out.println("Choose language:");
        System.out.println("1. EN");
        System.out.println("2. RU");
        System.out.println("3. KZ");
        System.out.print("Your choice: ");
        String choice = readLine();

        switch (choice) {
            case "2":
                return Language.RU;
            case "3":
                return Language.KZ;
            case "1":
            default:
                return Language.EN;
        }
    }

    private TeacherPosition readTeacherPosition() {
        System.out.println("Choose teacher position:");
        System.out.println("1. TUTOR");
        System.out.println("2. LECTOR");
        System.out.println("3. SENIOR_LECTOR");
        System.out.println("4. PROFESSOR");
        System.out.print("Your choice: ");
        String choice = readLine();

        switch (choice) {
            case "2":
                return TeacherPosition.LECTOR;
            case "3":
                return TeacherPosition.SENIOR_LECTOR;
            case "4":
                return TeacherPosition.PROFESSOR;
            case "1":
            default:
                return TeacherPosition.TUTOR;
        }
    }

    private ManagerType readManagerType() {
        System.out.println("Choose manager type:");
        System.out.println("1. OR");
        System.out.println("2. DEPARTMENT");
        System.out.println("3. DEAN_OFFICE");
        System.out.print("Your choice: ");
        String choice = readLine();

        switch (choice) {
            case "2":
                return ManagerType.DEPARTMENT;
            case "3":
                return ManagerType.DEAN_OFFICE;
            case "1":
            default:
                return ManagerType.OR;
        }
    }

    private void addAdminLog(String action, Admin admin) {
        dataStore.addLog(new LogEntry(action, LocalDateTime.now().toString(), admin.getLogin()));
    }

    private void openTechSupportMenu(TechSupportSpecialist specialist) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(LanguageManager.get("menu.tech.title"));
            System.out.println("1. View profile");
            System.out.println("2. View requests");
            System.out.println("3. Update request status");
            System.out.println("4. Send message");
            System.out.println("5. View my messages");
            System.out.println(LanguageManager.get("menu.logout"));
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    System.out.println(specialist);
                    break;
                case "2":
                    viewRequests();
                    break;
                case "3":
                    updateRequestStatus();
                    break;
                case "4":
                    sendMessage(specialist);
                    break;
                case "5":
                    viewMyMessages(specialist);
                    break;
                case "0":
                    inMenu = false;
                    System.out.println(LanguageManager.get("msg.logged.out"));
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void sendMessage(Employee sender) {
        System.out.print("Enter receiver employee login: ");
        String receiverLogin = readLine();

        User receiver = dataStore.findUserByLogin(receiverLogin);

        if (!(receiver instanceof Employee)) {
            System.out.println("Employee receiver not found.");
            return;
        }

        if (receiver.getLogin().equalsIgnoreCase(sender.getLogin())) {
            System.out.println("You cannot send a message to yourself.");
            return;
        }

        System.out.print("Enter message text: ");
        String text = readLine();

        Message message = new Message(
                sender.getLogin(),
                receiver.getLogin(),
                text,
                LocalDateTime.now().toString()
        );

        dataStore.addMessage(message);
        System.out.println("Message sent.");
    }

    private void viewMyMessages(Employee employee) {
        boolean found = false;

        for (Message message : dataStore.getMessages()) {
            if (message.getSenderLogin().equalsIgnoreCase(employee.getLogin())
                    || message.getReceiverLogin().equalsIgnoreCase(employee.getLogin())) {
                System.out.println(message);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No messages found.");
        }
    }

    private void viewResearchProfileForUser(User user) {
        ResearcherDecorator researcher = dataStore.findResearcherByUserLogin(user.getLogin());

        if (researcher == null) {
            System.out.println("This user does not have a researcher role.");
            return;
        }

        viewMyResearchProfile(researcher);
    }

    private void viewMyResearchProfile(ResearcherDecorator researcher) {
        System.out.println("Researcher: " + researcher.getResearcherName());
        System.out.println("H-index: " + researcher.calculateHIndex());
        System.out.println("Research papers:");
        researcher.printPapers(null);
    }

    private void openSearchMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println("=== SEARCH MENU ===");
            System.out.println("1. Search courses");
            System.out.println("2. Search news");
            System.out.println("3. Search research papers");
            System.out.println("4. Advanced regex search (courses)");
            System.out.println("5. Advanced regex search (users)");
            System.out.println("6. Advanced regex search (papers)");
            System.out.println("0. Back");
            System.out.print(LanguageManager.get("menu.choose"));

            String choice = readLine();

            switch (choice) {
                case "1":
                    searchCourses();
                    break;
                case "2":
                    searchNews();
                    break;
                case "3":
                    searchResearchPapers();
                    break;
                case "4":
                    System.out.print("Enter regex pattern: ");
                    String coursePattern = readLine();
                    searchService.searchCoursesByRegex(coursePattern).forEach(System.out::println);
                    break;
                case "5":
                    System.out.print("Enter regex pattern: ");
                    String userPattern = readLine();
                    searchService.searchUsersByRegex(userPattern).forEach(System.out::println);
                    break;
                case "6":
                    System.out.print("Enter regex pattern: ");
                    String paperPattern = readLine();
                    searchService.searchPapersByRegex(paperPattern).forEach(System.out::println);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println(LanguageManager.get("msg.invalid.option"));
            }
        }
    }

    private void searchCourses() {
        System.out.print("Enter keyword: ");
        String keyword = readLine();

        List<Course> results = searchService.searchCoursesByKeyword(keyword);

        if (results.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        results.forEach(System.out::println);
    }

    private void searchNews() {
        System.out.print("Enter keyword: ");
        String keyword = readLine();

        List<News> results = searchService.searchNewsByKeyword(keyword);

        if (results.isEmpty()) {
            System.out.println("No news found.");
            return;
        }

        results.forEach(System.out::println);
    }

    private void searchResearchPapers() {
        System.out.print("Enter keyword: ");
        String keyword = readLine();

        List<model.research.ResearchPaper> results = searchService.searchResearchPapersByKeyword(keyword);

        if (results.isEmpty()) {
            System.out.println("No research papers found.");
            return;
        }

        results.forEach(System.out::println);
    }

    private void registerStudentForCourse(Student student) {
        printAllCourses();

        System.out.print("Enter course code: ");
        String courseCode = readLine();

        Course course = dataStore.findCourseByCode(courseCode);

        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        try {
            Registration registration = registrationService.registerStudentToCourse(student, course);
            System.out.println("Registration created: " + registration);
        } catch (CreditLimitExceededException e) {
            System.out.println(e.getMessage());
        }
    }

    private void putMarks() {
        System.out.print("Enter student ID: ");
        String studentId = readLine();

        System.out.print("Enter course code: ");
        String courseCode = readLine();

        System.out.print("Enter first attestation: ");
        double first = Double.parseDouble(readLine());

        System.out.print("Enter second attestation: ");
        double second = Double.parseDouble(readLine());

        System.out.print("Enter final exam: ");
        double finalExam = Double.parseDouble(readLine());

        Mark mark = markService.createMark(first, second, finalExam);
        try {
            markService.addMarkToStudentTranscript(studentId, courseCode, mark);
            System.out.println("Mark added successfully.");
        } catch (MaxFailsExceededException e) {
            System.out.println("Warning: " + e.getMessage());
        }
    }

    private void approveRegistration() {
        List<Registration> pendingRegistrations = registrationService.getPendingRegistrations();

        if (pendingRegistrations.isEmpty()) {
            System.out.println("No pending registrations.");
            return;
        }

        for (int i = 0; i < pendingRegistrations.size(); i++) {
            System.out.println((i + 1) + ". " + pendingRegistrations.get(i));
        }

        System.out.print("Choose registration number to approve: ");
        int choice = Integer.parseInt(readLine());

        if (choice < 1 || choice > pendingRegistrations.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        Registration registration = pendingRegistrations.get(choice - 1);
        registrationService.approveRegistration(registration);

        System.out.println("Registration approved: " + registration);
    }

    private void assignTeacherToCourse() {
        printAllCourses();

        System.out.print("Enter course code: ");
        String courseCode = readLine();

        Course course = dataStore.findCourseByCode(courseCode);

        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        System.out.print("Enter teacher login: ");
        String teacherLogin = readLine();

        User user = dataStore.findUserByLogin(teacherLogin);

        if (!(user instanceof Teacher)) {
            System.out.println("Teacher not found.");
            return;
        }

        course.assignTeacher(teacherLogin);
        System.out.println("Teacher assigned to course: " + course);
    }

    private void viewManagerStatisticalReport() {
        int totalRegistrations = dataStore.getRegistrations().size();
        Map<String, Integer> registrationStatusCounts = new HashMap<>();

        for (Registration registration : dataStore.getRegistrations()) {
            String status = registration.getStatus().toString();
            registrationStatusCounts.put(status, registrationStatusCounts.getOrDefault(status, 0) + 1);
        }

        for (CourseStatus status : CourseStatus.values()) {
            registrationStatusCounts.putIfAbsent(status.toString(), 0);
        }

        Map<String, Integer> requestStatusCounts = new HashMap<>();
        Map<String, Integer> requestTypeCounts = new HashMap<>();

        for (Request request : dataStore.getRequests()) {
            String status = request.getStatus().toString();
            String type = request.getRequestType();

            requestStatusCounts.put(status, requestStatusCounts.getOrDefault(status, 0) + 1);
            requestTypeCounts.put(type, requestTypeCounts.getOrDefault(type, 0) + 1);
        }

        int teacherCount = 0;
        double totalRating = 0;

        for (User user : dataStore.getUsers()) {
            if (user instanceof Teacher) {
                teacherCount++;
                totalRating += ((Teacher) user).getRating();
            }
        }

        double averageTeacherRating = 0;

        if (teacherCount > 0) {
            averageTeacherRating = totalRating / teacherCount;
        }

        int totalPapers = researchService.getAllPapersFromAllJournals().size();

        System.out.println();
        System.out.println("=== MANAGER STATISTICAL REPORT ===");
        System.out.println("Total courses: " + dataStore.getCourses().size());
        System.out.println("Total users: " + dataStore.getUsers().size());
        System.out.println("Total registrations: " + totalRegistrations);
        System.out.println("Registrations by status: " + registrationStatusCounts);
        System.out.println("Requests by status: " + requestStatusCounts);
        System.out.println("Requests by type: " + requestTypeCounts);
        System.out.println("Teacher count: " + teacherCount);
        System.out.println("Average teacher rating: " + String.format("%.2f", averageTeacherRating));
        System.out.println("Research paper count: " + totalPapers);
    }

    private void createNews() {
        System.out.print("Enter news title: ");
        String title = readLine();

        System.out.print("Enter news content: ");
        String content = readLine();

        System.out.print("Enter topic: ");
        String topic = readLine();

        News news = newsService.createNews(title, content, topic, false, "2026-04-19");
        System.out.println("News created: " + news);

        System.out.print("Do you want to add a comment now? (yes/no): ");
        String answer = readLine();

        if (answer.equalsIgnoreCase("yes")) {
            System.out.print("Enter author name: ");
            String author = readLine();

            System.out.print("Enter comment text: ");
            String text = readLine();

            Comment comment = new Comment(author, text, "2026-04-19");
            newsService.addComment(news, comment);

            System.out.println("Comment added.");
        }
    }

    private void createPinnedResearchNews() {
        System.out.print("Enter pinned research news title: ");
        String title = readLine();

        System.out.print("Enter pinned research news content: ");
        String content = readLine();

        News news = newsService.createPinnedResearchNews(title, content, "2026-04-19");
        System.out.println("Pinned research news created: " + news);
    }

    private void announceTopCitedResearcher() {
        System.out.print("Enter year for top researcher (or press Enter for all time): ");
        String year = readLine();
        String topResearcher;
        int citations;

        if (year.isEmpty()) {
            topResearcher = researchService.findTopCitedResearcher();
            citations = topResearcher != null ? researchService.getTotalCitationsForResearcher(topResearcher) : 0;
        } else {
            topResearcher = researchService.findTopCitedResearcherOfYear(year);
            citations = topResearcher != null ? researchService.getTotalCitationsForResearcher(topResearcher) : 0;
        }

        if (topResearcher == null) {
            System.out.println("No researcher data found.");
            return;
        }

        News news = newsService.createPinnedResearchNews(
                "Top Cited Researcher Announcement",
                "Top cited researcher: " + topResearcher + " with total citations: " + citations,
                "2026-04-19"
        );

        System.out.println("Announcement created: " + news);
    }

    private void viewAllNews() {
        List<News> allNews = newsService.getSortedNewsPinnedFirst();

        if (allNews.isEmpty()) {
            System.out.println("No news found.");
            return;
        }

        allNews.forEach(System.out::println);
    }

    private void viewRequests() {
        List<Request> requests = requestService.getAllRequests();

        if (requests.isEmpty()) {
            System.out.println("No requests found.");
            return;
        }

        requests.forEach(System.out::println);
    }

    private void updateRequestStatus() {
        List<Request> requests = requestService.getAllRequests();

        if (requests.isEmpty()) {
            System.out.println("No requests found.");
            return;
        }

        for (int i = 0; i < requests.size(); i++) {
            System.out.println((i + 1) + ". " + requests.get(i));
        }

        System.out.print("Choose request number: ");
        int requestNumber = Integer.parseInt(readLine());

        if (requestNumber < 1 || requestNumber > requests.size()) {
            System.out.println("Invalid request number.");
            return;
        }

        Request request = requests.get(requestNumber - 1);

        System.out.println("1. Mark viewed");
        System.out.println("2. Accept");
        System.out.println("3. Reject");
        System.out.println("4. Mark done");
        System.out.print("Choose status action: ");

        String action = readLine();

        switch (action) {
            case "1":
                requestService.markViewed(request);
                break;
            case "2":
                requestService.accept(request);
                break;
            case "3":
                requestService.reject(request);
                break;
            case "4":
                requestService.markDone(request);
                break;
            default:
                System.out.println("Invalid action.");
                return;
        }

        System.out.println("Updated request: " + request);
    }

    private void createRequest(String authorLogin) {
        System.out.print("Enter request ID: ");
        String id = readLine();

        System.out.print("Enter request text: ");
        String text = readLine();

        UrgencyLevel urgencyLevel = readUrgencyLevel();

        if (urgencyLevel == null) {
            System.out.println("Invalid urgency level.");
            return;
        }

        Request request = requestService.createRequest(
                id,
                authorLogin,
                text,
                urgencyLevel,
                LocalDateTime.now().toString()
        );
        System.out.println("Request created: " + request);
    }

    private void createTeacherComplaint(Teacher teacher) {
        String id = "C" + (dataStore.getRequests().size() + 1);

        System.out.print("Enter complaint text: ");
        String text = readLine();

        UrgencyLevel urgencyLevel = readUrgencyLevel();

        if (urgencyLevel == null) {
            System.out.println("Invalid urgency level.");
            return;
        }

        Request complaint = requestService.createComplaint(
                id,
                teacher.getLogin(),
                text,
                urgencyLevel,
                LocalDateTime.now().toString()
        );

        System.out.println("Complaint sent: " + complaint);
    }

    private UrgencyLevel readUrgencyLevel() {
        System.out.println("Choose urgency level:");
        System.out.println("1. LOW");
        System.out.println("2. MEDIUM");
        System.out.println("3. HIGH");
        System.out.print("Your choice: ");

        String urgencyChoice = readLine();

        switch (urgencyChoice) {
            case "1":
                return UrgencyLevel.LOW;
            case "2":
                return UrgencyLevel.MEDIUM;
            case "3":
                return UrgencyLevel.HIGH;
            default:
                return null;
        }
    }

    private void viewJournals() {
        List<model.research.Journal> journals = researchService.getAllJournals();

        if (journals.isEmpty()) {
            System.out.println("No journals found.");
            return;
        }

        journals.forEach(System.out::println);
    }

    private void viewResearchProjects() {
        List<model.research.ResearchProject> projects = researchService.getAllResearchProjects();

        if (projects.isEmpty()) {
            System.out.println("No research projects found.");
            return;
        }

        projects.forEach(System.out::println);
    }

    private void viewAllResearchPapers() {
        List<model.research.ResearchPaper> papers = researchService.getAllPapersFromAllJournals();

        if (papers.isEmpty()) {
            System.out.println("No research papers found.");
            return;
        }

        for (int i = 0; i < papers.size(); i++) {
            System.out.println((i + 1) + ". " + papers.get(i));
        }

        System.out.println("Sort by:");
        System.out.println("1. Citations");
        System.out.println("2. Date");
        System.out.println("3. Pages");
        System.out.print("Choose sort: ");
        String sortChoice = readLine();

        PaperSorterContext sorter;

        switch (sortChoice) {
            case "2":
                sorter = new PaperSorterContext(new SortByDate());
                break;
            case "3":
                sorter = new PaperSorterContext(new SortByPages());
                break;
            default:
                sorter = new PaperSorterContext(new SortByCitations());
                break;
        }

        List<model.research.ResearchPaper> sortedPapers = new ArrayList<>(papers);
        sorter.sort(sortedPapers);

        System.out.println("Sorted papers: " + sorter.getStrategyName());

        for (int i = 0; i < sortedPapers.size(); i++) {
            System.out.println((i + 1) + ". " + sortedPapers.get(i));
        }

        System.out.println("1. Show Plain Text citations");
        System.out.println("2. Show Bibtex citations");
        System.out.print("Choose citation format: ");
        String choice = readLine();

        if (choice.equals("1")) {
            for (model.research.ResearchPaper paper : sortedPapers) {
                System.out.println(researchService.getPaperCitation(paper, CitationFormat.PLAIN_TEXT));
            }
        } else if (choice.equals("2")) {
            for (model.research.ResearchPaper paper : sortedPapers) {
                System.out.println(researchService.getPaperCitation(paper, CitationFormat.BIBTEX));
            }
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void publishPaperToJournal() {
        List<model.research.Journal> journals = researchService.getAllJournals();

        if (journals.isEmpty()) {
            System.out.println("No journals found.");
            return;
        }

        for (int i = 0; i < journals.size(); i++) {
            System.out.println((i + 1) + ". " + journals.get(i));
        }

        System.out.print("Choose journal number: ");
        int journalNumber = Integer.parseInt(readLine());

        if (journalNumber < 1 || journalNumber > journals.size()) {
            System.out.println("Invalid journal number.");
            return;
        }

        System.out.print("Enter paper title: ");
        String title = readLine();

        System.out.print("Enter authors: ");
        String authors = readLine();

        System.out.print("Enter journal name: ");
        String journalName = readLine();

        System.out.print("Enter pages: ");
        int pages = Integer.parseInt(readLine());

        System.out.print("Enter publication year/date: ");
        String publicationDate = readLine();

        System.out.print("Enter citations: ");
        int citations = Integer.parseInt(readLine());

        System.out.print("Enter DOI: ");
        String doi = readLine();

        model.research.ResearchPaper paper = new model.research.ResearchPaper(
                title, authors, journalName, pages, publicationDate, citations, doi
        );

        model.research.Journal journal = journals.get(journalNumber - 1);
        researchService.publishPaperToJournal(journal, paper);

        System.out.println("Paper published to journal: " + journal.getName());
    }

    private void addPaperToProject() {
        List<model.research.ResearchProject> projects = researchService.getAllResearchProjects();
        List<model.research.ResearchPaper> papers = researchService.getAllPapersFromAllJournals();

        if (projects.isEmpty()) {
            System.out.println("No research projects found.");
            return;
        }

        if (papers.isEmpty()) {
            System.out.println("No research papers found.");
            return;
        }

        System.out.println("Choose project:");
        for (int i = 0; i < projects.size(); i++) {
            System.out.println((i + 1) + ". " + projects.get(i));
        }
        System.out.print("Your choice: ");
        int projectNumber = Integer.parseInt(readLine());

        if (projectNumber < 1 || projectNumber > projects.size()) {
            System.out.println("Invalid project number.");
            return;
        }

        System.out.println("Choose paper:");
        for (int i = 0; i < papers.size(); i++) {
            System.out.println((i + 1) + ". " + papers.get(i));
        }
        System.out.print("Your choice: ");
        int paperNumber = Integer.parseInt(readLine());

        if (paperNumber < 1 || paperNumber > papers.size()) {
            System.out.println("Invalid paper number.");
            return;
        }

        model.research.ResearchProject project = projects.get(projectNumber - 1);
        model.research.ResearchPaper paper = papers.get(paperNumber - 1);

        researchService.addPaperToProject(project, paper);

        System.out.println("Paper added to project successfully.");
    }

    private void rateTeacher() {
        System.out.print("Enter teacher login: ");
        String teacherLogin = readLine();

        User user = dataStore.findUserByLogin(teacherLogin);

        if (!(user instanceof Teacher)) {
            System.out.println("Teacher not found.");
            return;
        }

        Teacher teacher = (Teacher) user;

        System.out.print("Enter rating (0 to 5): ");
        double rating = Double.parseDouble(readLine());

        ratingService.rateTeacher(teacher, rating);
        System.out.println("Teacher rating updated: " + teacher);
    }

    private void markAttendance() {
        System.out.print("Enter student ID: ");
        String studentId = readLine();

        System.out.print("Enter course code: ");
        String courseCode = readLine();

        System.out.println("1. Present");
        System.out.println("2. Absent");
        System.out.print("Choose attendance status: ");
        String choice = readLine();

        switch (choice) {
            case "1":
                attendanceService.markPresent(studentId, courseCode);
                System.out.println("Attendance marked as present.");
                break;
            case "2":
                attendanceService.markAbsent(studentId, courseCode);
                System.out.println("Attendance marked as absent.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private void viewAttendanceRecords() {
        List<AttendanceRecord> records = attendanceService.getAllAttendanceRecords();

        if (records.isEmpty()) {
            System.out.println("No attendance records found.");
            return;
        }

        records.forEach(System.out::println);
    }

    private void viewAssignedCourses(Teacher teacher) {
        boolean found = false;

        for (Course course : dataStore.getCourses()) {
            if (course.isTeacherAssigned(teacher.getLogin())) {
                System.out.println(course);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No assigned courses found.");
        }
    }

    private void viewStudentsForTeacher(Teacher teacher) {
        boolean found = false;

        for (Course course : dataStore.getCourses()) {
            if (course.isTeacherAssigned(teacher.getLogin())) {
                System.out.println("Course: " + course.getTitle() + " (" + course.getCourseCode() + ")");
                boolean anyStudent = false;

                for (Registration registration : dataStore.getRegistrations()) {
                    if (registration.getCourseCode().equalsIgnoreCase(course.getCourseCode())
                            && registration.isActive()) {
                        User user = findStudentUserByStudentId(registration.getStudentId());

                        if (user != null) {
                            System.out.println("  - " + user);
                            anyStudent = true;
                        }

                        found = true;
                    }
                }

                if (!anyStudent) {
                    System.out.println("  (no active students)");
                }
            }
        }

        if (!found) {
            System.out.println("No assigned courses or no students found.");
        }
    }

    private void viewTeacherMarkReport(Teacher teacher) {
        System.out.println();
        System.out.println("=== MARK REPORT FOR TEACHER: " + teacher.getName() + " ===");
        boolean found = false;

        for (Course course : dataStore.getCourses()) {
            if (!course.isTeacherAssigned(teacher.getLogin())) {
                continue;
            }

            System.out.println();
            System.out.println("Course: " + course.getTitle() + " (" + course.getCourseCode() + ")");
            int count = 0;
            double totalSum = 0;
            int passed = 0;
            int failed = 0;

            for (Registration registration : dataStore.getRegistrations()) {
                if (!registration.getCourseCode().equalsIgnoreCase(course.getCourseCode())) {
                    continue;
                }

                Transcript transcript = dataStore.getTranscript(registration.getStudentId());

                if (transcript != null && transcript.getMark(course.getCourseCode()) != null) {
                    Mark mark = transcript.getMark(course.getCourseCode());
                    double total = mark.calculateTotal();
                    totalSum += total;
                    count++;

                    if (total >= 50) {
                        passed++;
                    } else {
                        failed++;
                    }

                    System.out.println("  Student: " + registration.getStudentId()
                            + " | Total: " + total
                            + " | Grade: " + mark.getGrade());
                }

                found = true;
            }

            if (count > 0) {
                System.out.printf("  Average: %.2f | Passed: %d | Failed: %d%n",
                        totalSum / count, passed, failed);
            } else {
                System.out.println("  No marks recorded.");
            }
        }

        if (!found) {
            System.out.println("No data found.");
        }
    }

    private void viewTeacherOfCourse() {
        printAllCourses();

        System.out.print("Enter course code: ");
        String code = readLine();
        Course course = dataStore.findCourseByCode(code);

        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        if (course.getAssignedTeacherLogins().isEmpty()) {
            System.out.println("No teachers assigned to this course.");
            return;
        }

        for (String login : course.getAssignedTeacherLogins()) {
            User user = dataStore.findUserByLogin(login);

            if (user != null) {
                System.out.println(user);
            }
        }
    }

    private void viewStudentsSorted() {
        System.out.println("Sort by:");
        System.out.println("1. GPA (descending)");
        System.out.println("2. Name (alphabetically)");
        System.out.print("Choose: ");
        String choice = readLine();

        List<Student> students = new ArrayList<>();

        for (User user : dataStore.getUsers()) {
            if (user instanceof Student) {
                students.add((Student) user);
            }
        }

        if (choice.equals("1")) {
            students.sort((firstStudent, secondStudent) ->
                    Double.compare(secondStudent.getGpa(), firstStudent.getGpa()));
            System.out.println("Students sorted by GPA:");
        } else {
            students.sort((firstStudent, secondStudent) ->
                    firstStudent.getName().compareToIgnoreCase(secondStudent.getName()));
            System.out.println("Students sorted alphabetically:");
        }

        if (students.isEmpty()) {
            System.out.println("No students found.");
        } else {
            students.forEach(System.out::println);
        }
    }

    private void viewAllRequestsForManager() {
        List<Request> requests = dataStore.getRequests();

        if (requests.isEmpty()) {
            System.out.println("No requests found.");
            return;
        }

        System.out.println("=== ALL REQUESTS AND COMPLAINTS ===");
        requests.forEach(System.out::println);
    }

    private void manageStudentOrganizations(Student student) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println("=== STUDENT ORGANIZATIONS ===");
            System.out.println("1. View all organizations");
            System.out.println("2. Join organization");
            System.out.println("3. Create organization (become head)");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = readLine();

            switch (choice) {
                case "1":
                    if (dataStore.getOrganizations().isEmpty()) {
                        System.out.println("No organizations.");
                    } else {
                        dataStore.getOrganizations().forEach(System.out::println);
                    }
                    break;
                case "2":
                    System.out.print("Enter organization name: ");
                    String organizationName = readLine();
                    StudentOrganization organization = dataStore.findOrganizationByName(organizationName);

                    if (organization == null) {
                        System.out.println("Organization not found.");
                    } else {
                        organization.addMember(student);
                        System.out.println("Joined: " + organization.getName());
                    }
                    break;
                case "3":
                    System.out.print("Enter new organization name: ");
                    String newName = readLine();
                    System.out.print("Enter description: ");
                    String description = readLine();
                    StudentOrganization newOrganization = new StudentOrganization(newName, description);
                    newOrganization.setHead(student);
                    dataStore.addOrganization(newOrganization);
                    System.out.println("Organization created: " + newOrganization);
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void writeRecommendationLetter(Teacher teacher) {
        System.out.print("Enter student ID: ");
        String studentId = readLine();
        String studentName = "Unknown";

        for (User user : dataStore.getUsers()) {
            if (user instanceof Student) {
                Student student = (Student) user;

                if (student.getStudentId().equalsIgnoreCase(studentId)) {
                    studentName = student.getName();
                    break;
                }
            }
        }

        System.out.print("Enter purpose (e.g. Scholarship, Job): ");
        String purpose = readLine();
        System.out.print("Enter letter content: ");
        String content = readLine();

        RecommendationLetter letter = new RecommendationLetter(
                teacher.getLogin(),
                teacher.getName(),
                studentName,
                studentId,
                content,
                java.time.LocalDate.now().toString(),
                purpose
        );

        dataStore.addRecommendationLetter(letter);
        System.out.println("Recommendation letter created:");
        System.out.println(letter);
    }

    private void viewMyRecommendationLetters(Student student) {
        List<RecommendationLetter> letters = dataStore.findLettersByStudentId(student.getStudentId());

        if (letters.isEmpty()) {
            System.out.println("No recommendation letters found.");
        } else {
            letters.forEach(System.out::println);
        }
    }

    private void manageSchedule() {
        System.out.println();
        System.out.println("=== SCHEDULE ===");
        System.out.println("1. View all schedules");
        System.out.println("2. Create schedule for course");
        System.out.print("Choose: ");
        String choice = readLine();

        if (choice.equals("1")) {
            List<model.academic.Schedule> schedules = scheduleService.getAllSchedules();

            if (schedules.isEmpty()) {
                System.out.println("No schedules found.");
            } else {
                schedules.forEach(System.out::println);
            }
        } else if (choice.equals("2")) {
            printAllCourses();

            System.out.print("Enter course code: ");
            String code = readLine();
            System.out.print("Enter teacher login: ");
            String teacherLogin = readLine();
            System.out.print("Enter semester (1 or 2): ");
            int semester = Integer.parseInt(readLine());
            System.out.print("Enter academic year (e.g. 2025): ");
            int academicYear = Integer.parseInt(readLine());

            model.academic.Schedule schedule = scheduleService.createSchedule(
                    code,
                    teacherLogin,
                    semester,
                    academicYear
            );

            if (schedule != null) {
                System.out.println("Schedule created:");
                System.out.println(schedule);
            } else {
                System.out.println("Course not found.");
            }
        }
    }

    private User findStudentUserByStudentId(String studentId) {
        for (User user : dataStore.getUsers()) {
            if (user instanceof Student) {
                Student student = (Student) user;

                if (student.getStudentId().equalsIgnoreCase(studentId)) {
                    return user;
                }
            }
        }

        return null;
    }

    private void printAllCourses() {
        if (dataStore.getCourses().isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        dataStore.getCourses().forEach(System.out::println);
    }

    private void printAllRegistrations() {
        if (dataStore.getRegistrations().isEmpty()) {
            System.out.println("No registrations found.");
            return;
        }

        dataStore.getRegistrations().forEach(System.out::println);
    }
}
