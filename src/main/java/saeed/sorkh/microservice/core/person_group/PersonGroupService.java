package saeed.sorkh.microservice.core.person_group;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersonGroupService {

    private final PersonGroupRepo personGroupRepo;

    @Transactional
    public PersonGroupE create() {
        return personGroupRepo.save(new PersonGroupE());
    }

}
