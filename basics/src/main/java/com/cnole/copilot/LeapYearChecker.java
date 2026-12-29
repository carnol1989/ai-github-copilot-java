package com.cnole.copilot;

public class LeapYearChecker {
    public static void main(String[] args) {
        int year = 2024; // Example year, you can change this to test other years.
        System.out.println(year + " is a leap year? " + isLeapYear(year));
    }

    public static boolean isLeapYear(int year) {
        // Correct leap year calculation:
        // A year is a leap year if it is divisible by 400,
        // or divisible by 4 but not divisible by 100.
        return (year % 400 == 0) || (year % 4 == 0 && year % 100 != 0);
    }
}

