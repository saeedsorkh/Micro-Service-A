package saeed.sorkh.microservice.core.person;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import saeed.sorkh.microservice.core.person_group.PersonGroupE;

@RestController
@RequestMapping("${api.base-url}/person")
@RequiredArgsConstructor
public class PersonController {

    private static final int BULK_COUNT = 5_000_000;

    @Value("${message.queue.person}")
    private String queueName;

    private final PersonService personService;
    private final RabbitTemplate rabbitTemplate;

    @PostMapping("/generate-single")
    @Transactional
    public ResponseEntity<String> generatePerson(@RequestBody PersonDTO personDTO) {
        personService.create(personDTO);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/generate")
    @Transactional
    public ResponseEntity<String> generateBulkPersons() {
        PersonGroupE personGroupE = personService.create(BULK_COUNT, "fn", "ln");

        try {
            sendCleanupRequest(personGroupE.getId().toString());
            return new ResponseEntity<>("Persons generated successfully, also cleanup request send.", HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Persons generated successfully,but failed to send cleanup request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/generate/sql")
    public ResponseEntity<String> generateBulkPersonsUsingPureSql() {
        PersonGroupE personGroupE = personService.createUsingPureSql(BULK_COUNT, "fn", "ln");

        try {
            sendCleanupRequest(personGroupE.getId().toString());
            return new ResponseEntity<>("Persons generated successfully, also cleanup request send.", HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Persons generated successfully,but failed to send cleanup request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void sendCleanupRequest(String personGroupId) {
        rabbitTemplate.convertAndSend(queueName, personGroupId);
    }
}
