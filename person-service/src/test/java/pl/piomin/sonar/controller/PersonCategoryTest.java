package pl.piomin.sonar.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.piomin.sonar.model.Gender;
import pl.piomin.sonar.model.Person;
import pl.piomin.sonar.model.PersonCategory;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonCategoryTest {

    private static Person bornYearsAgo(int years) {
        LocalDate birth = LocalDate.now().minusYears(years).minusDays(1);
        Date date = Date.from(birth.atStartOfDay(ZoneId.systemDefault()).toInstant());
        return new Person(1, "A", "B", date, Gender.FEMALE);
    }

    @ParameterizedTest
    @CsvSource({
            "0, KID", "10, KID", "11, TEENAGER", "17, TEENAGER",
            "18, GROWN", "30, GROWN", "59, GROWN", "60, PENSIONARY", "85, PENSIONARY"
    })
    void categoryIsBasedOnAgeInYears(int years, PersonCategory expected) {
        assertEquals(expected, PersonController.categoryFor(bornYearsAgo(years)));
    }
}
