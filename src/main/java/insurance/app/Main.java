package insurance.app;

import insurance.infrastructure.InMemoryAccountRepository;
import insurance.service.AccountManager;
import insurance.service.AccountRepository;
import java.util.Scanner;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AccountRepository accounts = new InMemoryAccountRepository();
        DemoData.load(accounts);

        ConsoleApp app = new ConsoleApp(new Scanner(System.in), System.out, new AccountManager(accounts));
        app.run();
    }
}
