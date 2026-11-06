# My Profile — TC_001

This TestNG test reuses `NavigationFunctions.navigateToSignInPage()` and
`SignInFunctions.signInUsingCredentials()`, then opens
`https://test.ineedtofindsomeonefor.com/me`.

It selects Seeker and updates the display name, profile picture, gender, country
code, city, and bio with the Excel TC_001 values. The image is the existing
`src/main/java/com/ineedtofindsomeonefor/ui/images/fahad.jpg`. The test confirms the
default crop, saves, checks `Profile updated.`, reloads, and verifies that the
fields and uploaded picture persist.

## Setup and run

1. Copy the structure from
   `src/main/resources/TestData/Authentication/auth.example.json` into the empty
   `auth.json` in the same folder, and fill `loginEmail` and `loginPassword` with
   a valid test account. `greetingText` is only required when running the existing
   `SignInTest` separately.
2. Use Chrome and JDK 24 or newer, as required by `pom.xml`. Maven currently uses
   JDK 17 by default on this machine; an installed JDK 25 can be selected in
   PowerShell:

   ```powershell
   $env:JAVA_HOME = 'C:\Users\Fahad\.jdks\openjdk-25.0.2'
   $env:Path = $env:JAVA_HOME + '\bin;' + $env:Path
   ```

3. Run from the project root:

   ```powershell
   mvn -Dtest=MyProfileTest test
   ```

The profile data is in `src/main/resources/TestData/MyProfile/myprofile.json`.
Authentication's ID is `TC-001`; the Excel profile ID is `TC_001`. Login is done
once per test class and the profile page is opened before each test method.
The test saves the specified values to the configured test account.

## Locators and validation

My Profile locators in `MyProfilePage` use relative XPaths matched to field
labels, button text, and attributes. For example, the display name locator is
`//label[normalize-space()='Display name']/following-sibling::input`.
The photo preview and crop-dialog controls have separate relative XPaths.

TC_001 and TC_002 cover the Seeker role. The existing login flow retains its
existing locators. Use the configured test credentials and JDK 24 or newer when
running the browser tests.
