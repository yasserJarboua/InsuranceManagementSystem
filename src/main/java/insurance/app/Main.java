package insurance.app;

import insurance.domain.Individual;
import insurance.domain.User;
import insurance.infrastructure.InMemoryAccountRepository;
import insurance.service.AccountManager;
import insurance.service.AccountRepository;
import java.util.Date;
import java.util.Scanner;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AccountRepository accounts = new InMemoryAccountRepository();

        accounts.save(new Individual(User.builder()
                .firstName("Yassine")
                .lastName("Benali")
                .email("yassine@gmail.com")
                .password("456789")
                .age(26)
                .job("Engineer")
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

        ConsoleApp app = new ConsoleApp(new Scanner(System.in), System.out, new AccountManager(accounts));
        app.run();
    }
}
