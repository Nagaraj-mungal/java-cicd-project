package com.devops.cicd;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class EmployeeController {

    @Value("${APP_VERSION:1.0.0}")
    private String appVersion;

    record Employee(int id, String name, String department) {}

    @GetMapping("/")
    public String home() {
        return "Java CI/CD Application is Running!";
    }

    @GetMapping("/api/employees")
    public List<Employee> getEmployees() {

        return List.of(
            new Employee(1, "Nagaraj", "DevOps"),
            new Employee(2, "Rahul", "Development"),
            new Employee(3, "Priya", "Testing")
        );
    }

    @GetMapping("/api/version")
    public String getVersion() {
        return "Application Version: " + appVersion;
    }
}