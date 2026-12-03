package insurance.app;

import insurance.domain.Individual;
import insurance.domain.User;
import insurance.service.AccountRepository;
import java.util.Date;

final class DemoData {

    private DemoData() {
    }

    static void load(AccountRepository accounts) {
        accounts.save(new Individual(User.builder()
                .firstName("Kübra")
                .lastName("Özgan")
                .email("kubra@hotmail.com")
                .password("124768")
                .age(24)
                .job("Developer")
                .lastLogin(new Date())
                .build()));
        accounts.save(new Individual(User.builder()
                .firstName("Ashley")
                .lastName("Ander")
                .email("ash@hotmail.com")
                .password("112233")
                .age(28)
                .job("Teacher")
                .lastLogin(new Date())
                .build()));
    }
}
