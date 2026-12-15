package org.example.view;

import org.example.repositories.GroupTutoringRepository;
import org.example.repositories.IndividualTutoringRepository;
import org.example.repositories.StudentRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ConsoleMain {
    public static void main(String[] args) {
        int studentId;
        studentId = userLogin();
        mainMenu(studentId);
    }

    public static int userLogin(){
        Scanner scn = new Scanner(System.in);
        int studentId;
        boolean flag;
        do {
            System.out.println("Enter User ID: ");
            studentId = scn.nextInt();
            flag = StudentRepository.existsById(studentId);
            if (!flag){
                System.out.println("Invalid ID");
            }
        } while (!flag);
        return studentId;
    }

    public static void mainMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        do {
            System.out.println("Welcome: "+ StudentRepository.getStudentName(studentId));
            System.out.println("||Enrolls Tutorings : 1 || Cancel a Tutoring : 2 || See Calendar : 3 || See History : 4 || Close : -1");
            opt = scn.nextInt();
            switch (opt){
                case 1:
                    enrollsTutoringsMenu(studentId);
                    break;
                case 2:
                    cancelTutoringMenu(studentId);
                    break;
                case 3:
                    calendarMenu(studentId);
                    break;
                case 4:
                    historyMenu(studentId);
                    break;
                default:
                    break;
            }

        } while (opt != -1);
        scn.close();
    }

    public static void historyMenu(int studentId){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("Yours individuals tutorings");
        IndividualTutoringRepository.getIndividualTutoring(studentId).stream()
                .filter(t -> LocalDateTime.parse(t.getDate(), formatter).isBefore(LocalDateTime.now()))
                .forEach(System.out::println);
        System.out.println("Yours Groups tutorings");
        GroupTutoringRepository.getGroupalTutoring(studentId).stream()
                .filter(t -> LocalDateTime.parse(t.getDate(), formatter).isBefore(LocalDateTime.now()))
                .forEach(System.out::println);
    }

    public static void calendarMenu(int studentId){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("Yours individuals tutorings");
        IndividualTutoringRepository.getIndividualTutoring(studentId).stream()
                .filter(t -> LocalDateTime.parse(t.getDate(), formatter).isAfter(LocalDateTime.now()))
                .forEach(System.out::println);
        System.out.println("Yours Groups tutorings");
        GroupTutoringRepository.getGroupalTutoring(studentId).stream()
                .filter(t -> LocalDateTime.parse(t.getDate(), formatter).isAfter(LocalDateTime.now()))
                .forEach(System.out::println);
    }

    public static void cancelTutoringMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        System.out.println("Cancel Tutoring Menu:");
        System.out.println("|| Cancel Individual Tutoring Menu: 1 || Cancel Group Tutoring Menu: 2 || Back Menu: 0");
        opt = scn.nextInt();
        switch (opt){
            case 1:
                cancelIndividualTutoringMenu(studentId);
                break;
            case 2:
                cancelGroupTutoringMenu(studentId);
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid Option");
                break;
        }
    }

    public static void cancelGroupTutoringMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        do {
            System.out.println("Cancel Group Tutoring Menu");
            System.out.println("|| See my Group Tutorings: 1 || Cancel my Group Tutoring: 2 || Back menu: 0");
            opt = scn.nextInt();
            switch (opt){
                case 1:
                    GroupTutoringRepository.getGroupalTutoring(studentId).forEach(System.out::println);
                    break;
                case 2:
                    System.out.println("Tutoring ID : ");
                    opt = scn.nextInt();
                    GroupTutoringRepository.cancelGroupal(opt,studentId);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option");
                    break;
            }
        } while (opt != 0);
    }

    public static void cancelIndividualTutoringMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        do {
            System.out.println("Cancel Individual Tutoring Menu");
            System.out.println("|| See my individuals Tutorings: 1 || Cancel my individual Tutoring: 2 || Back menu: 0");
            opt = scn.nextInt();
            switch (opt){
                case 1:
                    IndividualTutoringRepository.getIndividualTutoring(studentId).forEach(System.out::println);
                    break;
                case 2:
                    System.out.println("Tutoring ID : ");
                    opt = scn.nextInt();
                    IndividualTutoringRepository.cancelIndividual(opt,studentId);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option");
                    break;
            }
        } while (opt != 0);
    }

    public static void enrollsTutoringsMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        System.out.println("Enrolls Tutorings menu: ");
        System.out.println("|| Enroll Individual tutoring: 1 || Enroll Group Tutoring: 2 || Back : 0");
        opt = scn.nextInt();
        switch (opt){
            case 1:
                enrollsIndividualTutoringsMenu(studentId);
                break;
            case 2:
                enrollsGroupTutoringsMenu(studentId);
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid number");
        }
    }

    public static void enrollsGroupTutoringsMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        String optstr;
        do {
            System.out.println("Enrolls Group Tutorings Menu:");
            System.out.println("|| See all available tutorings: 1 || Search tutoring by subject: 2 || Search tutoring by date: 3 || Enroll a tutoring: 4 || Back Menu: 0 ");
            opt = scn.nextInt();
            switch (opt){
                case 1:
                    System.out.println("Subjects ID: Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    GroupTutoringRepository.getAvalibleTutoring(studentId).forEach(System.out::println);
                    break;
                case 2:
                    System.out.println("Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    System.out.println("Subject ID: ");
                    opt = scn.nextInt();
                    GroupTutoringRepository.searchGroupalTutorings(opt).forEach(System.out::println);
                    break;
                case 3:
                    System.out.println("Enter date (YYYY-MM-DD): ");
                    optstr = scn.next();
                    System.out.println("Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    GroupTutoringRepository.searchGroupTutoringsByDate(optstr).forEach(System.out::println);
                    break;
                case 4:
                    System.out.println("Tutoring ID: ");
                    opt = scn.nextInt();
                    GroupTutoringRepository.enrrollTutoring(opt,studentId);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option");
                    break;
            }
        } while (opt != 0);
    }

    public static void enrollsIndividualTutoringsMenu(int studentId){
        Scanner scn = new Scanner(System.in);
        int opt;
        String optstr;
        do {
            System.out.println("Enrolls Individual Tutorings Menu:");
            System.out.println("|| See all available tutorings: 1 || Search tutoring by subject: 2 || Search tutoring by date: 3 || Enroll a tutoring: 4 || Back Menu: 0 ");
            opt = scn.nextInt();
            switch (opt){
                case 1:
                    System.out.println("Subjects ID: Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    IndividualTutoringRepository.getAllAvailableTutorings().forEach(System.out::println);
                    break;
                case 2:
                    System.out.println("Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    System.out.println("Subject ID: ");
                    opt = scn.nextInt();
                    IndividualTutoringRepository.searchIndividualTutorings(opt).forEach(System.out::println);
                    break;
                case 3:
                    System.out.println("Enter date (YYYY-MM-DD): ");
                    optstr = scn.next();
                    System.out.println("Mathematical Analysis 1: 1 || Introduction to Programming: 2 || Data Structures: 3 || Linear Algebra: 4 || Databases 1: 5");
                    IndividualTutoringRepository.searchIndividualTutoringsByDate(optstr).forEach(System.out::println);
                    break;
                case 4:
                    System.out.println("Tutoring ID: ");
                    opt = scn.nextInt();
                    IndividualTutoringRepository.enrollTutoring(opt,studentId);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option");
                    break;
            }
        } while (opt != 0);
    }
}