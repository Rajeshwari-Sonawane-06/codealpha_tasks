package com.codealpha.student;

import java.util.*;

public class StudentTracker {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Stud> students = new ArrayList<>();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n1. Add Student");
            System.out.println("2. View Report");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewReport();
                case 3 -> System.exit(0);
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static void addStudent() {
        sc.nextLine();

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        Stud s = new Stud(name);

        System.out.print("Enter number of subjects: ");
        int n = sc.nextInt();

        for (int i = 1; i <= n; i++) {
            System.out.print("Enter marks: ");
            s.addMark(sc.nextInt());
        }

        students.add(s);
    }

    static void viewReport() {
        for (Stud s : students) {
            System.out.println("\nName: " + s.getName());
            System.out.println("Marks: " + s.getMarks());
            System.out.println("Average: " + s.getAverage());
            System.out.println("Grade: " + s.getGrade());
        }
    }
}