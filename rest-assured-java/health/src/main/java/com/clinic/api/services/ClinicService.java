package com.clinic.api.services;

import com.clinic.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Clinic API: doctors, patients and appointments. */
public class ClinicService {

    private final ApiClient client;

    public ClinicService(ApiClient client) {
        this.client = client;
    }

    public Response doctors(String specialty) {
        var spec = given().spec(client.spec());
        if (specialty != null) {
            spec.queryParam("specialty", specialty);
        }
        return spec.get("/api/doctors");
    }

    public Response patient(String patientId) {
        return given().spec(client.spec()).get("/api/patients/{id}", patientId);
    }

    public Response registerPatient(Map<String, Object> patient) {
        return given().spec(client.spec()).body(patient).post("/api/patients");
    }

    public Response book(String patientId, String doctorId, String slot) {
        return given().spec(client.spec())
                .body(Map.of("patientId", patientId, "doctorId", doctorId, "slot", slot))
                .post("/api/appointments");
    }

    public Response appointment(String appointmentId) {
        return given().spec(client.spec()).get("/api/appointments/{id}", appointmentId);
    }

    public Response cancel(String appointmentId) {
        return given().spec(client.spec()).delete("/api/appointments/{id}", appointmentId);
    }
}
