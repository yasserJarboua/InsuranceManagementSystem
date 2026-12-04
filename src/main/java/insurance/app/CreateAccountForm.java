package insurance.app;

import insurance.domain.Account;
import insurance.domain.Enterprise;
import insurance.domain.Individual;
import insurance.domain.User;
import insurance.service.AccountManager;
import insurance.service.EmailAlreadyUsedException;

class CreateAccountForm {

    private static final int MAX_AGE = 150;

    private final Prompt prompt;
    private final AccountManager accountManager;

    CreateAccountForm(Prompt prompt, AccountManager accountManager) {
        this.prompt = prompt;
        this.accountManager = accountManager;
    }

    void run() {
        prompt.say("1. Individual");
        prompt.say("2. Enterprise");
        int type = prompt.askChoice("Account type", 1, 2);

        String email = prompt.askEmail("Email");
        if (accountManager.isEmailUsed(email)) {
            prompt.say("This email is already used.");
            return;
        }

        User user = User.builder()
                .firstName(prompt.askText("First name"))
                .lastName(prompt.askText("Last name"))
                .email(email)
                .password(prompt.askNewPassword())
                .age(prompt.askChoice("Age", 0, MAX_AGE))
                .job(prompt.askText("Job"))
                .build();
        Account account = type == 1 ? new Individual(user) : new Enterprise(user);

        try {
            accountManager.createAccount(account);
            prompt.say("Account created. You can now log in.");
        } catch (EmailAlreadyUsedException e) {
            prompt.say("This email is already used.");
        }
    }
}
