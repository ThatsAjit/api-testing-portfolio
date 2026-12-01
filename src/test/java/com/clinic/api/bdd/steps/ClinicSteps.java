package com.clinic.api.bdd.steps;

import com.clinic.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ClinicSteps {

    private final ScenarioContext ctx;

    public ClinicSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I list all doctors")
    public void iListAllDoctors() {
        ctx.lastResponse(ctx.api().doctors(null));
    }

    @When("I list doctors with specialty {string}")
    public void iListDoctorsWithSpecialty(String specialty) {
        ctx.lastResponse(ctx.api().doctors(specialty));
    }

    @When("I fetch patient {string}")
    public void iFetchPatient(String patientId) {
        ctx.lastResponse(ctx.api().patient(patientId));
    }

    @When("I register a patient with:")
    public void iRegisterAPatientWith(Map<String, String> fields) {
        ctx.lastResponse(ctx.api().registerPatient(new LinkedHashMap<>(fields)));
    }

    @When("I book patient {string} with doctor {string} at {string}")
    public void iBookPatientWithDoctorAt(String patientId, String doctorId, String slot) {
        ctx.lastResponse(ctx.api().book(patientId, doctorId, slot));
    }

    @When("I fetch appointment {string}")
    public void iFetchAppointment(String appointmentId) {
        ctx.lastResponse(ctx.api().appointment(appointmentId));
    }

    @When("I cancel appointment {string}")
    public void iCancelAppointment(String appointmentId) {
        ctx.lastResponse(ctx.api().cancel(appointmentId));
    }

    @Then("the doctor list has {int} doctors")
    public void theDoctorListHasDoctors(int count) {
        List<Object> doctors = ctx.lastResponse().path("doctors");
        assertEquals(doctors.size(), count, "doctors.size");
    }

    @Then("every listed doctor has specialty {string}")
    public void everyListedDoctorHasSpecialty(String specialty) {
        List<String> specialties = ctx.lastResponse().path("doctors.specialty");
        assertFalse(specialties.isEmpty(), "No doctors");
        assertTrue(specialties.stream().allMatch(specialty::equals), "specialties: " + specialties);
    }

    @Then("the {string} starts with {string}")
    public void theFieldStartsWith(String path, String prefix) {
        String value = ctx.lastResponse().path(path);
        assertTrue(value != null && value.startsWith(prefix), path + " was " + value);
    }
}
