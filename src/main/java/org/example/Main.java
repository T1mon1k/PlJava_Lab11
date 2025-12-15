package org.example;

import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Connection c = DBConnection.getConnection();
             Scanner sc = new Scanner(System.in)) {
            int choice = 0;
            do {
                System.out.println("\n(1)  Показати всі відділи");
                System.out.println("(2)  Показати всіх співробітників");
                System.out.println("(3)  Показати всі завдання");
                System.out.println("(4)  Додати відділ");
                System.out.println("(5)  Додати співробітника");
                System.out.println("(6)  Додати завдання");
                System.out.println("(7)  Співробітники певного відділу");
                System.out.println("(8)  Завдання співробітника");
                System.out.println("(9)  Видалити співробітника");
                System.out.println("(10) Видалити завдання");
                System.out.println("(11) Видалити відділ");
                System.out.println("(0)  Вихід");
                System.out.print("Оберіть пункт: ");
                String input = sc.nextLine();
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Будь ласка, введіть номер пункту меню (число).");
                    continue;
                }
                try {
                    switch (choice) {
                        case 1 -> showDepartments(c);
                        case 2 -> showEmployees(c);
                        case 3 -> showTasks(c);
                        case 4 -> addDepartment(c, sc);
                        case 5 -> addEmployee(c, sc);
                        case 6 -> addTask(c, sc);
                        case 7 -> showEmployeesByDepartment(c, sc);
                        case 8 -> showTasksByEmployee(c, sc);
                        case 9 -> deleteEmployee(c, sc);
                        case 10 -> deleteTask(c, sc);
                        case 11 -> deleteDepartment(c, sc);
                        case 0 -> System.out.println("Завершення роботи.");
                        default -> System.out.println("Невірний вибір!");
                    }
                } catch (SQLException e) {
                    System.out.println("Помилка роботи з базою даних:");
                    System.out.println(e.getMessage());
                }
            } while (choice != 0);
        } catch (SQLException e) {
            System.out.println("Не вдалося підключитися до бази даних.");
            System.out.println(e.getMessage());
        }
    }

    static void showDepartments(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT * FROM departments");
        System.out.println("ID | Назва | Телефон");
        while (rs.next()) {
            System.out.println(rs.getInt("department_id") + " | " + rs.getString("name") + " | " +
                    rs.getString("phone"));
        }
    }

    static void showEmployees(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT * FROM employees");
        System.out.println("ID | ПІБ | Посада | ID відділу");
        while (rs.next()) {
            System.out.println(rs.getInt("employee_id") + " | " + rs.getString("last_name") + " " +
                            rs.getString("first_name") + " | " + rs.getString("position") + " | " +
                            rs.getInt("department_id"));
        }
    }

    static void showTasks(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT * FROM tasks");
        System.out.println("ID | Опис | ID співробітника");
        while (rs.next()) {
            System.out.println(rs.getInt("task_id") + " | " + rs.getString("description") + " | " +
                    rs.getInt("employee_id"));
        }
    }

    static void addDepartment(Connection c, Scanner sc) throws SQLException {
        System.out.print("Назва відділу: ");
        String name = sc.nextLine();
        System.out.print("Телефон: ");
        String phone = sc.nextLine();
        PreparedStatement ps = c.prepareStatement("INSERT INTO departments (name, phone) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.setString(2, phone);
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next()) {
            System.out.println("Відділ додано. ID = " + keys.getInt(1));
        }
    }

    static void addEmployee(Connection c, Scanner sc) throws SQLException {
        if (!hasAnyDepartments(c)) {
            System.out.println("Немає жодного відділу. Спочатку додайте відділ.");
            return;
        }
        showDepartments(c);
        System.out.print("Прізвище: ");
        String last = sc.nextLine();
        System.out.print("Імʼя: ");
        String first = sc.nextLine();
        System.out.print("Посада: ");
        String pos = sc.nextLine();
        int depId;
        while (true) {
            System.out.print("Введіть ID відділу: ");
            depId = sc.nextInt();
            sc.nextLine();
            if (departmentExists(c, depId)) {
                break;
            } else {
                System.out.println("Відділу з таким ID не існує. Спробуйте ще раз.");
            }
        }

        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO employees (last_name, first_name, position, department_id) " + "VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, last);
        ps.setString(2, first);
        ps.setString(3, pos);
        ps.setInt(4, depId);
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next()) {
            System.out.println("Співробітника додано. ID = " + keys.getInt(1));
        }
    }

    static boolean employeeExists(Connection c, int empId) throws SQLException {
        PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM employees WHERE employee_id = ?");
        ps.setInt(1, empId);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1) > 0;
    }

    static boolean hasAnyEmployees(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM employees");
        rs.next();
        return rs.getInt(1) > 0;
    }

    static boolean hasAnyTasks(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM tasks");
        rs.next();
        return rs.getInt(1) > 0;
    }

    static boolean hasAnyDepartments(Connection c) throws SQLException {
        ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM departments");
        rs.next();
        return rs.getInt(1) > 0;
    }

    static boolean departmentExists(Connection c, int depId) throws SQLException {
        PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM departments WHERE department_id = ?");
        ps.setInt(1, depId);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1) > 0;
    }

    static void addTask(Connection c, Scanner sc) throws SQLException {
        if (!hasAnyEmployees(c)) {
            System.out.println("Немає жодного співробітника. Спочатку додайте співробітника.");
            return;
        }
        showEmployees(c);
        System.out.print("Введіть опис завдання: ");
        String desc = sc.nextLine();
        int empId;
        while (true) {
            System.out.print("Введіть ID співробітника: ");
            empId = sc.nextInt();
            sc.nextLine();
            if (employeeExists(c, empId)) {
                break;
            } else {
                System.out.println("Співробітника з таким ID не існує. Спробуйте ще раз.");
            }
        }
        PreparedStatement ps = c.prepareStatement("INSERT INTO tasks (description, employee_id) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, desc);
        ps.setInt(2, empId);
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next()) {
            System.out.println("Завдання додано. ID = " + keys.getInt(1));
        }
    }

    static void showEmployeesByDepartment(Connection c, Scanner sc) throws SQLException {
        showDepartments(c);
        System.out.print("Введіть ID відділу: ");
        int depId = sc.nextInt();
        sc.nextLine();
        if (!departmentExists(c, depId)) {
            System.out.println("Відділу з таким ID не існує.");
            return;
        }
        PreparedStatement ps = c.prepareStatement("SELECT * FROM employees WHERE department_id = ?");
        ps.setInt(1, depId);
        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println(rs.getInt("employee_id") + " | " + rs.getString("last_name") + " " +
                    rs.getString("first_name"));
        }
        if (!found) {
            System.out.println("У цьому відділі немає співробітників.");
        }
    }

    static void showTasksByEmployee(Connection c, Scanner sc) throws SQLException {
        showEmployees(c);
        System.out.print("Введіть ID співробітника: ");
        int empId = sc.nextInt();
        sc.nextLine();
        if (!employeeExists(c, empId)) {
            System.out.println("Співробітника з таким ID не існує.");
            return;
        }
        PreparedStatement ps = c.prepareStatement("SELECT * FROM tasks WHERE employee_id = ?");
        ps.setInt(1, empId);
        ResultSet rs = ps.executeQuery();
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println(rs.getInt("task_id") + " | " + rs.getString("description"));
        }
        if (!found) {
            System.out.println("У цього співробітника немає завдань.");
        }
    }

    static void deleteEmployee(Connection c, Scanner sc) throws SQLException {
        if (!hasAnyEmployees(c)) {
            System.out.println("Немає жодного співробітника для видалення.");
            return;
        }
        showEmployees(c);
        int empId;
        while (true) {
            System.out.print("Введіть ID співробітника для видалення: ");
            empId = sc.nextInt();
            sc.nextLine();
            if (employeeExists(c, empId)) break;
            System.out.println("Співробітника з таким ID не існує. Спробуйте ще раз.");
        }
        PreparedStatement ps1 = c.prepareStatement("DELETE FROM tasks WHERE employee_id = ?");
        ps1.setInt(1, empId);
        ps1.executeUpdate();
        PreparedStatement ps2 = c.prepareStatement("DELETE FROM employees WHERE employee_id = ?");
        ps2.setInt(1, empId);
        ps2.executeUpdate();
        System.out.println("Співробітника видалено.");
    }

    static void deleteTask(Connection c, Scanner sc) throws SQLException {
        if (!hasAnyTasks(c)) {
            System.out.println("Немає жодного завдання для видалення.");
            return;
        }
        showTasks(c);
        System.out.print("Введіть ID завдання для видалення: ");
        int taskId = sc.nextInt();
        sc.nextLine();
        PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM tasks WHERE task_id = ?");
        check.setInt(1, taskId);
        ResultSet rs = check.executeQuery();
        rs.next();
        if (rs.getInt(1) == 0) {
            System.out.println("Завдання з таким ID не існує.");
            return;
        }
        PreparedStatement ps = c.prepareStatement("DELETE FROM tasks WHERE task_id = ?");
        ps.setInt(1, taskId);
        ps.executeUpdate();
        System.out.println("Завдання успішно видалено.");
    }

    static void deleteDepartment(Connection c, Scanner sc) throws SQLException {
        if (!hasAnyDepartments(c)) {
            System.out.println("Немає жодного відділу для видалення.");
            return;
        }
        showDepartments(c);
        System.out.print("Введіть ID відділу для видалення: ");
        int depId = sc.nextInt();
        sc.nextLine();
        PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM departments WHERE department_id = ?");
        check.setInt(1, depId);
        ResultSet rs = check.executeQuery();
        rs.next();
        if (rs.getInt(1) == 0) {
            System.out.println("Відділу з таким ID не існує.");
            return;
        }
        PreparedStatement checkEmp = c.prepareStatement("SELECT COUNT(*) FROM employees WHERE department_id = ?");
        checkEmp.setInt(1, depId);
        ResultSet rs2 = checkEmp.executeQuery();
        rs2.next();
        if (rs2.getInt(1) > 0) {
            System.out.println("Неможливо видалити відділ.");
            System.out.println("Спочатку видаліть співробітників.");
            return;
        }
        PreparedStatement ps = c.prepareStatement("DELETE FROM departments WHERE department_id = ?");
        ps.setInt(1, depId);
        ps.executeUpdate();
        System.out.println("Відділ успішно видалено.");
    }
}
