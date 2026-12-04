package insurance.app;

import insurance.domain.Account;
import insurance.domain.Address;
import insurance.domain.CarInsurance;
import insurance.domain.HealthInsurance;
import insurance.domain.Insurance;
import insurance.domain.ResidenceInsurance;
import insurance.domain.TravelInsurance;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;

class AccountMenu {

    private static final List<String> INSURANCE_TYPES = List.of("Car", "Health", "Residence", "Travel");
    private static final List<Supplier<Insurance>> INSURANCE_FACTORIES = List.of(
            CarInsurance::new, HealthInsurance::new, ResidenceInsurance::new, TravelInsurance::new);

    private final Prompt prompt;
    private final Account account;
    private final AccountPrinter printer;

    AccountMenu(Prompt prompt, Account account) {
        this.prompt = prompt;
        this.account = account;
        this.printer = new AccountPrinter(prompt.output());
    }

    void run() {
        while (true) {
            prompt.say("");
            prompt.say("1. Show my information");
            prompt.say("2. Add an address");
            prompt.say("3. Delete an address");
            prompt.say("4. Add an insurance");
            prompt.say("5. Show my insurances");
            prompt.say("0. Log out");
            int choice = prompt.askChoice("Choice", 0, 5);
            prompt.say("");
            switch (choice) {
                case 1 -> printer.showUserInfo(account);
                case 2 -> addAddress();
                case 3 -> deleteAddress();
                case 4 -> addInsurance();
                case 5 -> printer.showInsurances(account);
                default -> {
                    return;
                }
            }
        }
    }

    private void addAddress() {
        account.addAddress(prompt.askText("Address"));
        prompt.say("Address added.");
    }

    private void deleteAddress() {
        List<Address> addresses = account.getUser().getAddressList();
        if (addresses.isEmpty()) {
            prompt.say("You have no address.");
            return;
        }
        for (int i = 0; i < addresses.size(); i++) {
            prompt.say((i + 1) + ". " + addresses.get(i).getAddress());
        }
        int choice = prompt.askChoice("Address to delete (0 to cancel)", 0, addresses.size());
        if (choice == 0) {
            return;
        }
        account.deleteAdress(addresses.get(choice - 1));
        prompt.say("Address deleted.");
    }

    private void addInsurance() {
        for (int i = 0; i < INSURANCE_TYPES.size(); i++) {
            prompt.say((i + 1) + ". " + INSURANCE_TYPES.get(i));
        }
        int type = prompt.askChoice("Type", 1, INSURANCE_TYPES.size());
        Insurance insurance = INSURANCE_FACTORIES.get(type - 1).get();
        insurance.setName(prompt.askText("Name"));
        insurance.setPrice(prompt.askPrice("Base price"));
        Date start = prompt.askDate("Start date");
        Date end = prompt.askDate("End date");
        while (end.before(start)) {
            prompt.say("The end date must not be before the start date.");
            end = prompt.askDate("End date");
        }
        insurance.setStart(start);
        insurance.setEnd(end);
        account.addInsurance(insurance);
        prompt.say("Insurance added. Price: " + AccountPrinter.formatPrice(insurance.getPrice()));
    }
}
