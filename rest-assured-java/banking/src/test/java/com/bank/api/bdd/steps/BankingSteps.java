package com.bank.api.bdd.steps;

import com.bank.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class BankingSteps {

    private final ScenarioContext ctx;

    public BankingSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I fetch account {string}")
    public void iFetchAccount(String accountId) {
        ctx.lastResponse(ctx.api().account(accountId));
    }

    @When("I list the accounts of customer {string}")
    public void iListTheAccountsOfCustomer(String customerId) {
        ctx.lastResponse(ctx.api().customerAccounts(customerId));
    }

    @When("I deposit {double} into account {string}")
    public void iDepositIntoAccount(double amount, String accountId) {
        ctx.lastResponse(ctx.api().deposit(accountId, amount, "API test deposit"));
    }

    @When("I withdraw {double} from account {string}")
    public void iWithdrawFromAccount(double amount, String accountId) {
        ctx.lastResponse(ctx.api().withdraw(accountId, amount));
    }

    @When("I transfer {double} from {string} to {string}")
    public void iTransferFromTo(double amount, String from, String to) {
        ctx.lastResponse(ctx.api().transfer(from, to, amount));
    }

    @When("I transfer {double} from {string} without a destination account")
    public void iTransferWithoutADestination(double amount, String from) {
        ctx.lastResponse(ctx.api().transfer(from, null, amount));
    }

    @When("I list the transactions of account {string}")
    public void iListTheTransactionsOfAccount(String accountId) {
        ctx.lastResponse(ctx.api().transactions(accountId, null));
    }

    @When("I list the {string} transactions of account {string}")
    public void iListTheTypedTransactionsOfAccount(String type, String accountId) {
        ctx.lastResponse(ctx.api().transactions(accountId, type));
    }

    @Then("the account list has {int} accounts all owned by {string}")
    public void theAccountListHasAccountsAllOwnedBy(int count, String customerId) {
        List<String> owners = ctx.lastResponse().path("accounts.customerId");
        assertEquals(owners.size(), count, "accounts.size");
        assertTrue(owners.stream().allMatch(customerId::equals), "owners: " + owners);
    }

    @Then("the transaction reference starts with {string}")
    public void theTransactionReferenceStartsWith(String prefix) {
        String reference = ctx.lastResponse().path("reference");
        assertTrue(reference != null && reference.startsWith(prefix), "reference was " + reference);
    }

    @Then("the transaction list has {int} entries")
    public void theTransactionListHasEntries(int count) {
        List<Object> items = ctx.lastResponse().path("transactions");
        assertEquals(items.size(), count, "transactions.size");
    }

    @Then("every transaction has type {string}")
    public void everyTransactionHasType(String type) {
        List<String> types = ctx.lastResponse().path("transactions.type");
        assertFalse(types.isEmpty(), "No transactions");
        assertTrue(types.stream().allMatch(type::equals), "types: " + types);
    }

    @Then("every transaction has an id, a type, an amount and a date")
    public void everyTransactionHasIdTypeAmountDate() {
        List<Object> ids = ctx.lastResponse().path("transactions.id");
        List<Object> types = ctx.lastResponse().path("transactions.type");
        List<Object> amounts = ctx.lastResponse().path("transactions.amount");
        List<Object> dates = ctx.lastResponse().path("transactions.bookedOn");
        assertFalse(ids.isEmpty(), "No transactions");
        assertTrue(ids.stream().noneMatch(v -> v == null) && types.stream().noneMatch(v -> v == null)
                && amounts.stream().noneMatch(v -> v == null) && dates.stream().noneMatch(v -> v == null),
                "Incomplete transaction in " + ctx.lastResponse().asString());
    }
}
