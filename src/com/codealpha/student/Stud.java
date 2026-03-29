package com.codealpha.student;

import java.util.*;

public class Stud {

    private String name;
    private ArrayList<Integer> marks;

    public Stud(String name) {
        this.name = name;
        this.marks = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void addMark(int mark) {
        marks.add(mark);
    }

    public ArrayList<Integer> getMarks() {
        return marks;
    }

    public double getAverage() {
        int sum = 0;
        for (int m : marks) sum += m;
        return marks.size() > 0 ? (double) sum / marks.size() : 0;
    }

    public String getGrade() {
        double avg = getAverage();
        if (avg >= 80) return "A";
        else if (avg >= 60) return "B";
        else return "C";
    }
}