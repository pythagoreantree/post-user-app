package ru.post.PostUserApp.domain.generator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.post.PostUserApp.domain.User;
import ru.post.PostUserApp.domain.UserAddress;
import ru.post.PostUserApp.domain.UserContact;
import ru.post.PostUserApp.domain.UserPassport;
import ru.post.PostUserApp.repository.PostUserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Component
@ConditionalOnProperty(name = "application.generator.enabled", havingValue = "true")
public class UserDataGenerator implements CommandLineRunner {

    private static final Faker faker = new Faker(new Locale("ru"));
    private static final int BATCH_SIZE = 1000;
    private static final long TOTAL_USERS = 200_000;

    @Autowired
    private PostUserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("!!!!!!!!!! ГЕНЕРАТОР ЗАПУСТИЛСЯ !!!!!!!!!!");
        log.info("Начинаем генерацию {} пользователей...", TOTAL_USERS);

        List<User> batch = new ArrayList<>();

        for (long i = 0; i < TOTAL_USERS; i++) {
            User user = generateUser();
            batch.add(user);

            if (batch.size() >= BATCH_SIZE) {
                userRepository.saveAll(batch);
                batch.clear();

                double percent = (i * 100.0) / TOTAL_USERS;
                log.info("Прогресс: {:.2f}% ({}/{})", percent, i, TOTAL_USERS);
            }
        }

        // Сохраняем остаток
        if (!batch.isEmpty()) {
            userRepository.saveAll(batch);
        }

        log.info("Генерация завершена!");
    }

    private static User generateUser() {
        User user = new User();
        user.setUuid(UUID.randomUUID());

        // ФИО
        user.setLastName(faker.name().lastName());
        user.setFirstName(faker.name().firstName());
        if (faker.random().nextDouble() < 0.85) {
            user.setMiddleName(faker.name().firstName());
        }

        // Дата рождения (от 18 до 80 лет)
        user.setBirthDate(faker.timeAndDate().birthday(18, 80));

        // Статус (95% активны)
        user.setActive(faker.random().nextDouble() < 0.95);

        // Тип (70% физлица, 30% юрлица)
        boolean isOrg = faker.random().nextDouble() < 0.3;
        user.setOrganization(isOrg);
        if (isOrg) {
            user.setOrganizationName(faker.company().name());
            user.setInn(generateInn(true));
        } else {  // 50% физлиц имеют ИНН
            if (faker.random().nextDouble() < 0.8) {
                user.setInn(generateInn(false));
            }
        }

        // Генерируем связанные сущности
        user.setAddress(generateAddress(user));
        user.setContacts(generateContacts(user));
        user.setPassport(generatePassport(user));

        return user;
    }

    private static UserAddress generateAddress(User user) {
        UserAddress address = new UserAddress();
        address.setUser(user);

        address.setPostalCode(faker.number().digits(6));
        address.setCountry("Россия");

        // 80% Москва/МО, 20% другие регионы
        if (faker.random().nextDouble() < 0.8) {
            // 80% Москва и область
            if (faker.random().nextDouble() < 0.6) {  // 60% от этих 80% = Москва
                address.setCity("Москва");
                address.setRegion("Москва");
            } else {
                // Города Московской области
                String[] moCities = {"Балашиха", "Подольск", "Химки", "Королёв", "Мытищи", "Люберцы"};
                address.setCity(moCities[faker.random().nextInt(moCities.length)]);
                address.setRegion("Московская область");
            }
        } else {
            // 20% другие регионы
            address.setCity(faker.address().cityName());
            address.setRegion(faker.address().state());
        }

        address.setStreet(faker.address().streetName());
        address.setHouse(faker.address().streetAddressNumber());

        if (faker.bool().bool()) {  // 50% с корпусом *
            address.setBuilding(faker.number().digit());
        }

        if (!user.isOrganization() && faker.random().nextDouble() < 0.7) {
            address.setApartment(String.valueOf(faker.number().numberBetween(1, 500)));
        }

        address.setAddressType("REGISTRATION");

        return address;
    }

    private static List<UserContact> generateContacts(User user) {
        List<UserContact> contacts = new ArrayList<>();

        // Email (95% есть)
        if (faker.random().nextDouble() < 0.95) {
            UserContact email = new UserContact();
            email.setUser(user);
            email.setContactType("EMAIL");
            email.setContactValue(faker.internet().emailAddress());
            email.setPrimary(faker.bool().bool());
            contacts.add(email);
        }

        // Телефон (98% есть)
        if (faker.random().nextDouble() < 0.98) {
            UserContact phone = new UserContact();
            phone.setUser(user);
            phone.setContactType("PHONE");
            phone.setContactValue(faker.phoneNumber().cellPhone());
            phone.setPrimary(!contacts.isEmpty() ? !contacts.get(0).isPrimary() : true);
            contacts.add(phone);
        }

        return contacts;
    }

    private static UserPassport generatePassport(User user) {
        UserPassport passport = new UserPassport();
        passport.setUser(user);

        passport.setSeries(faker.number().digits(4));
        passport.setNumber(faker.number().digits(6));

        String[] issuedBy = {
                "УФМС России по г. Москве",
                "Отделом УФМС России по Московской области",
                "МВД России",
                "Паспортно-визовым управлением",
                "ТП №" + faker.number().numberBetween(1, 100) + " отдела УФМС"
        };
        passport.setIssuedBy(faker.options().nextElement(issuedBy));
        passport.setIssuedDate(faker.timeAndDate().birthday(18, 60));

        passport.setDepartmentCode(faker.number().digits(3) + "-" + faker.number().digits(3));

        return passport;
    }

    private static String generateInn(boolean isOrganization) {
        if (isOrganization) {
            // ИНН юрлица - 10 цифр
            return faker.number().digits(10);
        } else {
            // ИНН физлица - 12 цифр
            return faker.number().digits(12);
        }
    }
}
