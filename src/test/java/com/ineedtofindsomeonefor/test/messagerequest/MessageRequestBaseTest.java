package com.ineedtofindsomeonefor.test.messagerequest;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.testng.annotations.BeforeClass;

import java.util.List;

/** Signed-in browser setup shared by message request tests. */
public class MessageRequestBaseTest extends BaseTest {
    public MessageRequestBaseTest() {
        super("TestData/Authentication/auth.json");
    }

    @BeforeClass(alwaysRun = true)
    public void signInForMessageRequestTests() {
        List<TestData> credentials = JsonHandler.getTestDataListById(
                "TestData/Authentication/auth.json", "TC-001");
        if (credentials.isEmpty() || credentials.get(0).getLoginEmail() == null
                || credentials.get(0).getLoginPassword() == null
                || credentials.get(0).getLoginEmail().isBlank()
                || credentials.get(0).getLoginPassword().isBlank()) {
            throw new IllegalStateException("Valid TC-001 credentials are required in "
                    + "TestData/Authentication/auth.json for message request tests");
        }

        TestData account = credentials.get(0);
        new NavigationFunctions(driver).navigateToSignInPage();
        HomePage homePage = new SignInFunctions(driver)
                .signInUsingCredentials(account.getLoginEmail(), account.getLoginPassword());
        homePage.getGreetingText();
    }
}
