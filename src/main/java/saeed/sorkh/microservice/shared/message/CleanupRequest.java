package saeed.sorkh.microservice.shared.message;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CleanupRequest {

    private UUID personGroupId;
}