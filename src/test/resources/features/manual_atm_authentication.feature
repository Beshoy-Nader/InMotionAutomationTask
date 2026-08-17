Feature: ATM Authentication

  Background:
    Given the ATM authentication system is available and functional

  # ==========================================
  # PHASE 1: THUMBPRINT VERIFICATION
  # ==========================================

  @T1
  Scenario: Valid thumbprint proceeds to PIN verification
    Given the user has a registered thumbprint
    When the user provides a valid thumbprint
    Then the thumbprint should be successfully matched
    And the user should proceed to PIN verification


  @T2
  Scenario: Invalid thumbprint on first attempt prompts retry
    When the user provides an invalid thumbprint
    Then the thumbprint should not be matched
    And the user should be asked whether to repeat thumbprint verification


  @T3
  Scenario: Invalid thumbprint with no retry ends authentication
    When the user provides an invalid thumbprint
    And the user chooses not to repeat thumbprint verification
    Then the authentication process should end
    And the user should not access PIN verification
    And the user should not access ATM transactions


  @T4
  Scenario: Invalid thumbprint retry once then succeeds
    Given the user has a registered thumbprint
    When the user provides an invalid thumbprint
    And the user chooses to repeat thumbprint verification
    And the user provides a valid thumbprint
    Then the thumbprint should be successfully matched
    And the user should proceed to PIN verification


  @T5
  Scenario: Invalid thumbprint multiple retries then succeeds
    Given the user has a registered thumbprint
    When the user fails thumbprint verification 2 or 3 times
    And the user chooses to repeat thumbprint verification after each failure
    And the user provides a valid thumbprint
    Then the thumbprint should be successfully matched
    And the user should proceed to PIN verification


  # ==========================================
  # PHASE 2: PIN VERIFICATION
  # ==========================================

  @P1
  Scenario: Correct PIN on first attempt grants access
    Given the user has successfully passed thumbprint verification
    And the PIN attempt count is zero
    When the user enters the correct PIN
    Then the PIN should be successfully verified
    And the user should proceed to the ATM transaction


  @P2
  Scenario: Incorrect PIN on first attempt allows retry
    Given the user has successfully passed thumbprint verification
    And the PIN attempt count is zero
    When the user enters an incorrect PIN
    Then the PIN should be rejected
    And the PIN attempt count should be one
    And the system should return the user to PIN verification


  @P3
  Scenario: Correct PIN on second attempt grants access
    Given the user has successfully passed thumbprint verification
    And the user has one failed PIN attempt
    When the user enters the correct PIN
    Then the PIN should be successfully verified
    And the user should proceed to the ATM transaction


  @P4
  Scenario: Correct PIN on third attempt grants access
    Given the user has successfully passed thumbprint verification
    And the user has two failed PIN attempts
    When the user enters the correct PIN
    Then the PIN should be successfully verified
    And the user should proceed to the ATM transaction


  @P5
  Scenario: Three incorrect PIN attempts end authentication
    Given the user has successfully passed thumbprint verification
    When the user enters an incorrect PIN on attempt 1
    And the user enters an incorrect PIN on attempt 2
    And the user enters an incorrect PIN on attempt 3
    Then the PIN attempt count should reach the configured maximum of 3
    And the authentication process should end
    And the user should not access the ATM transaction


  @P6
  Scenario: User cannot enter another PIN after maximum attempts
    Given the user has successfully passed thumbprint verification
    And the user has reached the maximum allowed PIN attempts of 3
    When the user attempts to enter another PIN
    Then the system should not allow another PIN attempt
    And the authentication process should remain terminated


  # ==========================================
  # PHASE 3: SECURITY AND ISOLATION
  # ==========================================

  @S1
  Scenario: PIN verification cannot be bypassed
    Given the user has successfully passed thumbprint verification
    When the user attempts to access the ATM transaction without entering a PIN
    Then the system should deny access to the ATM transaction


  @S2
  Scenario: User cannot access ATM without complete authentication
    Given the user has not successfully completed authentication
    When the user attempts to access the ATM transaction
    Then the system should deny access to the ATM transaction


  @S3
  Scenario: Failed thumbprint does not consume PIN attempts
    Given the user starts a new authentication session
    And the PIN attempt count is zero
    When the user provides an invalid thumbprint
    And the user chooses to repeat thumbprint verification
    And the user provides a valid thumbprint
    Then the PIN attempt count should remain zero


  @S4
  Scenario: Failed PIN does not invalidate successful thumbprint
    Given the user has successfully passed thumbprint verification
    When the user enters an incorrect PIN
    And the user is allowed to retry
    Then the successful thumbprint verification should remain valid
    And the user should return directly to PIN verification
    And the user should not return to thumbprint verification


  # ==========================================
  # PHASE 4: SESSION MANAGEMENT
  # ==========================================

  @SS1
  Scenario: New session resets PIN attempt count
    Given the previous authentication session ended after maximum failed PIN attempts
    When the user starts a new authentication session
    Then the PIN attempt count should be reset to 0


  @SS2
  Scenario: New session starts from thumbprint verification
    Given the authentication process has ended
    When the user starts a new authentication session
    Then the system should display thumbprint verification
    And the PIN verification step should not be displayed
    And the user should not continue directly to the ATM transaction


  @SS3
  Scenario: Previous authentication state is not restored
    Given the authentication process has ended
    When the user attempts to continue the previous authentication flow
    Then the system should not restore the previous authentication state


  # ==========================================
  # PHASE 5: END-TO-END INTEGRATION
  # ==========================================

  @E1
  Scenario: Successful authentication with no retries
    Given the user has valid authentication credentials
    When the user provides a valid thumbprint
    And the user enters the correct PIN on the first attempt
    Then the user should proceed to the ATM transaction


  @E2
  Scenario: Successful authentication after thumbprint retry
    Given the user has valid authentication credentials
    When the user provides an invalid thumbprint
    And the user chooses to repeat thumbprint verification
    And the user provides a valid thumbprint
    And the user enters the correct PIN
    Then the user should proceed to the ATM transaction


  @E3
  Scenario: Successful authentication after PIN retry
    Given the user has valid authentication credentials
    When the user provides a valid thumbprint
    And the user enters an incorrect PIN
    And the user retries PIN verification
    And the user enters the correct PIN
    Then the user should proceed to the ATM transaction


  @E4
  Scenario: Successful authentication after both thumbprint and PIN retries
    Given the user has valid authentication credentials
    When the user provides an invalid thumbprint
    And the user chooses to repeat thumbprint verification
    And the user provides a valid thumbprint
    And the user enters an incorrect PIN
    And the user retries PIN verification
    And the user enters the correct PIN
    Then the user should proceed to the ATM transaction


  @E5
  Scenario: Authentication fails when user cancels thumbprint retry
    Given the ATM authentication process is started
    When the user provides an invalid thumbprint
    And the user chooses not to repeat thumbprint verification
    Then the authentication process should end
    And the user should not access the ATM transaction


  @E6
  Scenario: Authentication fails after exhausting all PIN attempts
    Given the user has successfully passed thumbprint verification
    When the user enters an incorrect PIN on attempt 1
    And the user enters an incorrect PIN on attempt 2
    And the user enters an incorrect PIN on attempt 3
    Then the authentication process should end
    And the user should not access the ATM transaction


  # ==========================================
  # PHASE 6: DECISION TABLES
  # ==========================================

  @D1
  Scenario Outline: Thumbprint verification decision matrix
    Given the user is at the thumbprint verification step
    When the thumbprint result is "<thumbprint_result>"
    And the user chooses "<user_choice>"
    Then the expected next step should be "<next_step>"

    Examples:
      | thumbprint_result | user_choice  | next_step                       |
      | Valid             | Not required | PIN verification                |
      | Invalid           | Yes          | Thumbprint verification again   |
      | Invalid           | No           | Authentication ended            |


  @D2
  Scenario Outline: PIN verification decision matrix
    Given the user has successfully passed thumbprint verification
    And the user has "<failed_attempts>" failed PIN attempts
    When the user enters a "<pin_result>" PIN
    Then the next state should be "<next_state>"

    Examples:
      | failed_attempts | pin_result | next_state              |
      | 0               | Correct    | ATM transaction access  |
      | 0               | Incorrect  | PIN verification        |
      | 1               | Correct    | ATM transaction access  |
      | 1               | Incorrect  | PIN verification        |
      | 2               | Correct    | ATM transaction access  |
      | 2               | Incorrect  | Authentication ended    |


  @D3
  Scenario Outline: ATM transaction access matrix
    Given the thumbprint result is "<thumbprint_result>"
    And the PIN result is "<pin_result>"
    When the user attempts to access the ATM transaction
    Then ATM access should be "<atm_access>"

    Examples:
      | thumbprint_result | pin_result | atm_access |
      | Valid             | Correct    | GRANTED    |
      | Valid             | Incorrect  | DENIED     |
      | Invalid           | Correct    | DENIED     |
      | Invalid           | Incorrect  | DENIED     |


  @D4
  Scenario Outline: Authentication outcome matrix
    Given the thumbprint outcome is "<thumbprint_outcome>"
    And the PIN outcome is "<pin_outcome>"
    When authentication processing is completed
    Then the final result should be "<final_result>"

    Examples:
      | thumbprint_outcome | pin_outcome | final_result                    |
      | Matched            | Correct     | ATM transaction access          |
      | Matched            | Incorrect   | PIN retry or end                |
      | Unmatched          | Not checked | Thumbprint retry or end         |