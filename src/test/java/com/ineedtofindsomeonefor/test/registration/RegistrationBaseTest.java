package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.test.BaseTest;

/**
 * Loads registration test data and shares the common browser setup.
 */
public class RegistrationBaseTest extends BaseTest {

    public RegistrationBaseTest() {
        super("TestData/Registration/register.json");
    }
}
