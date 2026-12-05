package pl.piomin.sonar.controller;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Set;
import java.util.logging.Logger;

import org.springframework.web.bind.annotation.*;

import pl.piomin.sonar.exception.AuthenticationException;
import pl.piomin.sonar.exception.EntityNotFoundException;
import pl.piomin.sonar.model.Person;
import pl.piomin.sonar.model.PersonCategory;
import pl.piomin.sonar.model.data.PersonRepository;
import pl.piomin.sonar.service.AuthorizationService;

/**
 * Main controller
 * @author minkowp
 *
 */
@RestController
public class PersonController {

    private static final Logger LOGGER = Logger.getLogger(PersonController.class.getName());

    private static final int THRESHOLD_KID = 11;
    private static final int THRESHOLD_TEENAGER = 18;
    private static final int THRESHOLD_GROWN = 60;

    private final AuthorizationService authService;
    private final PersonRepository repository;

    public PersonController(AuthorizationService authService, PersonRepository repository) {
        this.authService = authService;
        this.repository = repository;
    }

    /**
     * Returning all persons
     * @param auth
     * @return
     * @throws AuthenticationException
     */
    @GetMapping
    public Set<Person> findAll(@RequestHeader("Authorization") String auth) throws AuthenticationException {
        LOGGER.info("Person.findAll");
        authService.authorize(auth);
        return repository.findAll();
    }

    /**
     * Returning all persons with lastName
     * @param lastName
     * @param auth
     * @return
     * @throws AuthenticationException
     */
    @GetMapping("/person/lastName/{lastName}")
    public Set<Person> findByLastName(@PathVariable String lastName,
                                      @RequestHeader("Authorization") String auth) throws AuthenticationException {
        LOGGER.info(() -> "Person.findByLastName: " + lastName);
        authService.authorize(auth);
        return repository.findByLastName(lastName);
    }

    /**
     * Returning all persons with lastName and firstName
     * @param lastName
     * @param firstName
     * @param auth
     * @return
     * @throws AuthenticationException
     */
    @GetMapping("/person/name/{lastName}/{firstName}")
    public Set<Person> findByName(@PathVariable String lastName,
                                  @PathVariable String firstName,
                                  @RequestHeader("Authorization") String auth)
            throws AuthenticationException {
        LOGGER.info(() -> "Person.findByName: " + lastName + ", " + firstName);
        authService.authorize(auth);
        return repository.findByName(lastName, firstName);
    }

    /**
     * Returning person with id
     * @param id
     * @param auth
     * @return
     * @throws AuthenticationException
     * @throws EntityNotFoundException
     */
    @GetMapping("/person/{id}")
    public Person findById(@PathVariable Integer id, @RequestHeader("Authorization") String auth)
            throws AuthenticationException, EntityNotFoundException {
        LOGGER.info(() -> "Person.findById: " + id);
        authService.authorize(auth);
        Person p = repository.findById(id);
        if (p == null) {
            throw new EntityNotFoundException("Person " + id + " not found");
        }
        p.setCategory(categoryFor(p));
        return p;
    }

    /**
     * Calculates the age category. Uses java.time instead of millisecond arithmetic,
     * which overflowed the int range in the original implementation.
     */
    static PersonCategory categoryFor(Person p) {
        LocalDate birth = p.getBirthDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        int years = Period.between(birth, LocalDate.now()).getYears();
        if (years < THRESHOLD_KID) {
            return PersonCategory.KID;
        } else if (years < THRESHOLD_TEENAGER) {
            return PersonCategory.TEENAGER;
        } else if (years < THRESHOLD_GROWN) {
            return PersonCategory.GROWN;
        }
        return PersonCategory.PENSIONARY;
    }

    /**
     * Adding new person
     * @param person
     * @param auth
     * @return
     * @throws AuthenticationException
     */
    @PostMapping("/person")
    public Person add(@RequestBody Person person, @RequestHeader("Authorization") String auth)
            throws AuthenticationException {
        LOGGER.info(() -> "Person.add: " + person);
        authService.authorize(auth);
        return repository.add(person);
    }

    /**
     * Updating existing person
     * @param person
     * @param auth
     * @return
     * @throws AuthenticationException
     */
    @PutMapping("/person")
    public Person update(@RequestBody Person person, @RequestHeader("Authorization") String auth)
            throws AuthenticationException {
        LOGGER.info(() -> "Person.update: " + person);
        authService.authorize(auth);
        return repository.update(person);
    }

    /**
     * Removing a person from a repository
     * @param person
     * @param auth
     * @throws AuthenticationException
     */
    @DeleteMapping("/person")
    public void remove(@RequestBody Person person, @RequestHeader("Authorization") String auth) throws AuthenticationException {
        LOGGER.info(() -> "Person.remove: " + person);
        authService.authorize(auth);
        repository.remove(person);
    }

}
