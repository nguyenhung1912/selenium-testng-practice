package vn.automation.exercise.tests;

import java.io.StringReader;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.automation.exercise.data.TestData;

/** Offline checks for fixture integrity and the data formats required by this assignment. */
public final class DataFileTest {
    @Test public void xlsAndCsvContainSameAuthenticationScenarios() {
        for (String table : List.of("users", "login", "validation")) {
            var csv = TestData.csv(table); var xls = TestData.xls(table);
            Assert.assertEquals(xls.size(), csv.size(), table);
            for (int i = 0; i < csv.size(); i++) Assert.assertEquals(xls.get(i).values(), csv.get(i).values(), table);
        }
    }
    @Test public void textDataPreservesLeadingZerosAndQuotedAddress() {
        for (var user : List.of(TestData.csv("users").get(0), TestData.xls("users").get(0))) {
            Assert.assertEquals(user.get("zipcode"), "001234");
            Assert.assertEquals(user.get("mobile"), "0901234567");
            Assert.assertEquals(user.get("address1"), "123 Test Street, District 1");
        }
    }
    @Test public void csvSupportsBomEscapedQuotesMultilineAndTrailingEmptyField() throws Exception {
        var rows = TestData.parseCsv(new StringReader("\uFEFFid,value,last\r\n1,\"a,\"\"b\"\"\nline\",\r\n"));
        Assert.assertEquals(rows, List.of(List.of("id","value","last"), List.of("1", "a,\"b\"\nline", "")));
    }
    @Test(expectedExceptions = IllegalArgumentException.class)
    public void malformedCsvFailsClearly() throws Exception { TestData.parseCsv(new StringReader("a,b\n1,\"unclosed")); }
    @Test public void reportsDoNotPrintPasswords() {
        var user = TestData.csv("users").get(0);
        Assert.assertFalse(user.toString().contains(user.get("password")));
    }
}
