/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Heart
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class MotorPH_PayrollSystem {

    // These lists store employee data from employees.csv
    // Each index represents one employee
    static ArrayList<String> employeeNumbers = new ArrayList<>();
    static ArrayList<String> employeeNames = new ArrayList<>();
    static ArrayList<String> employeeBirthdays = new ArrayList<>();
    static ArrayList<Double> employeeHourlyRates = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Load employee data first so we can use it later
        loadEmployees();

        System.out.println("=== MotorPH Payroll System ===");

        // Ask user for login
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Check if login is valid
        // Only 2 usernames allowed and 1 password
        if ((!username.equals("employee") && !username.equals("payroll_staff")) || !password.equals("12345")) {
            System.out.println("Incorrect username and/or password.");
            return;
        }

        // If user is employee → only view details
        if (username.equals("employee")) {
            System.out.print("Enter employee number: ");
            String employeeNumber = scanner.nextLine();
            showEmployeeDetails(employeeNumber);
        }

        // If user is payroll staff → compute salary
        if (username.equals("payroll_staff")) {
            System.out.print("Enter employee number: ");
            String employeeNumber = scanner.nextLine();
            processPayroll(employeeNumber);
        }

        scanner.close();
    }

    // Reads employee data from CSV file
    // This avoids hardcoding values (required in instruction)
    public static void loadEmployees() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("employees.csv"));
            String line;

            while ((line = reader.readLine()) != null) {

                // Skip empty lines
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");

                // Skip header or incomplete rows
                if (parts.length < 4 || parts[0].equalsIgnoreCase("employeeNumber")) continue;

                // Store data into lists
                employeeNumbers.add(parts[0].trim());
                employeeNames.add(parts[1].trim());
                employeeBirthdays.add(parts[2].trim());
                employeeHourlyRates.add(Double.parseDouble(parts[3].trim()));
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading employees.csv");
        }
    }

    // Finds employee index using employee number
    // This lets us access all details from the lists
    public static int findEmployeeIndex(String employeeNumber) {
        for (int i = 0; i < employeeNumbers.size(); i++) {
            if (employeeNumbers.get(i).equals(employeeNumber)) {
                return i;
            }
        }
        return -1;
    }

    // Displays basic employee information only
    public static void showEmployeeDetails(String employeeNumber) {

        int index = findEmployeeIndex(employeeNumber);

        if (index == -1) {
            System.out.println("Employee not found.");
            return;
        }

        System.out.println("\nEmployee Details:");
        System.out.println("Name: " + employeeNames.get(index));
        System.out.println("Birthday: " + employeeBirthdays.get(index));
        System.out.println("Hourly Rate: " + formatMoney(employeeHourlyRates.get(index)));
    }

    // Main payroll process:
    // 1. Get total hours from attendance file
    // 2. Compute salary
    // 3. Apply deductions
    // 4. Display result
    public static void processPayroll(String employeeNumber) {
    int index = findEmployeeIndex(employeeNumber);

        if (index == -1) {
            System.out.println("Employee not found.");
            return;
        }

        double totalHours = loadAttendanceHours(employeeNumber);

        if (totalHours == 0) {
            System.out.println("No attendance record found.");
            return;
        }

        double hourlyRate = employeeHourlyRates.get(index);

        // Compute gross salary
        double grossSalary = hourlyRate * totalHours;

        // Compute deductions
        double sss = computeSSS(grossSalary);
        double philHealth = computePhilHealth(grossSalary);
        double pagIbig = computePagIbig(grossSalary);
        double tax = computeIncomeTax(grossSalary);

        double totalDeductions = sss + philHealth + pagIbig + tax;

        // Final salary after deductions
        double netPay = grossSalary - totalDeductions;

        // Display payroll summary
        System.out.println("\n=== Payroll Summary ===");
        System.out.println("Employee: " + employeeNames.get(index));
        System.out.println("Hours Worked: " + formatNumber(totalHours));
        System.out.println("Gross Salary: " + formatMoney(grossSalary));
        System.out.println("SSS: " + formatMoney(sss));
        System.out.println("PhilHealth: " + formatMoney(philHealth));
        System.out.println("Pag-IBIG: " + formatMoney(pagIbig));
        System.out.println("Tax: " + formatMoney(tax));
        System.out.println("Net Pay: " + formatMoney(netPay));
    }

    // Reads attendance.csv and adds all working hours of employee
    // This allows automatic calculation instead of manual input
    public static double loadAttendanceHours(String employeeNumber) {

        double totalHours = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader("attendance.csv"));
            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");

                if (parts.length < 4 || parts[0].equalsIgnoreCase("employeeNumber")) continue;

                // Match employee number
                if (parts[0].trim().equals(employeeNumber)) {

                    String timeIn = parts[2].trim();
                    String timeOut = parts[3].trim();

                    totalHours += calculateWorkedHours(timeIn, timeOut);
                }
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading attendance.csv");
        }

        return totalHours;
    }

    // Converts time (HH:MM) into minutes for easier math
    public static int convertToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // Computes worked hours from time in and time out
    public static double calculateWorkedHours(String timeIn, String timeOut) {

        int start = convertToMinutes(timeIn);
        int end = convertToMinutes(timeOut);

        // Prevent negative or invalid time
        if (end <= start) return 0;

        return (end - start) / 60.0;
    }

    // Deduction formulas (simplified for school use)
    public static double computeSSS(double salary) {
        return salary * 0.045;
    }

    public static double computePhilHealth(double salary) {
        return salary * 0.025;
    }

    public static double computePagIbig(double salary) {
        return salary * 0.02;
    }

    public static double computeIncomeTax(double salary) {
        if (salary >= 10000) {
            return salary * 0.10;
        }
        return 0;
    }

    // Formats money output (clean display)
    public static String formatMoney(double value) {
        return String.format("PHP %.2f", value);
    }

    // Formats numbers to 2 decimal places
    public static String formatNumber(double value) {
        return String.format("%.2f", value);
    }
}    
    