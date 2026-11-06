# My Profile - TC_002

`MyProfileTest.verifyEmailFieldCannotBeEdited` reuses the existing class-level
login and opens `/me` before running. It selects Seeker, records the signed-in
account's email, and checks that the email input is read-only or disabled.

The test attempts to replace the email using native keyboard input, then checks
that the original value remains. It reloads the page and verifies both the email
value and the read-only/disabled state again. No Save Changes action is needed.

The email input uses this relative XPath in `MyProfilePage`:

```xpath
//label[normalize-space()='Email']/following-sibling::input
```

TC_002 data is in `src/main/resources/TestData/MyProfile/myprofile.json`.
`emailEditAttempt` must differ from the signed-in account email. The original
email is read from the page so the test can use the account in `auth.json`.

Run only TC_002 from the project root in PowerShell:

```powershell
$env:JAVA_HOME = 'C:\Users\Fahad\.jdks\openjdk-25.0.2'
$env:Path = $env:JAVA_HOME + '\bin;' + $env:Path
mvn '-Dtest=MyProfileTest#verifyEmailFieldCannotBeEdited' test
```

Run both profile tests with `mvn -Dtest=MyProfileTest test`. Each test opens the
profile page independently and neither test depends on the other's results.
