package com.hr.api.bdd.support;

import com.hr.api.client.ApiClient;
import com.hr.api.client.TrafficLogFilter;
import com.hr.api.services.AdminService;
import com.hr.api.services.EmployeeService;
import com.hr.api.services.SessionService;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Per-scenario state injected by PicoContainer: services sharing one cookie jar, the last response, created ids. */
public class ScenarioContext {

    private final TrafficLogFilter traffic = new TrafficLogFilter();
    private ApiClient client = new ApiClient(traffic);
    private SessionService session = new SessionService(client);
    private EmployeeService employees = new EmployeeService(client);
    private AdminService admin = new AdminService(client);

    private Response lastResponse;
    private final List<Integer> createdEmployees = new ArrayList<>();
    private final List<Integer> createdJobTitles = new ArrayList<>();
    private Map<String, Object> employeePayload;
    private Integer employeeNumber;

    public TrafficLogFilter traffic() {
        return traffic;
    }

    public SessionService session() {
        return session;
    }

    public EmployeeService employees() {
        return employees;
    }

    public AdminService admin() {
        return admin;
    }

    /** Drops the session cookie so later requests are anonymous. */
    public void forgetSession() {
        client = client.anonymous();
        session = new SessionService(client);
        employees = new EmployeeService(client);
        admin = new AdminService(client);
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request has been sent yet in this scenario");
        }
        return lastResponse;
    }

    public void lastResponse(Response response) {
        this.lastResponse = response;
    }

    public List<Integer> createdEmployees() {
        return createdEmployees;
    }

    public List<Integer> createdJobTitles() {
        return createdJobTitles;
    }

    public Map<String, Object> employeePayload() {
        return employeePayload;
    }

    public void employeePayload(Map<String, Object> payload) {
        this.employeePayload = payload;
    }

    public int employeeNumber() {
        if (employeeNumber == null) {
            throw new IllegalStateException("No employee has been created in this scenario");
        }
        return employeeNumber;
    }

    public void employeeNumber(int n) {
        this.employeeNumber = n;
        createdEmployees.add(n);
    }
}
