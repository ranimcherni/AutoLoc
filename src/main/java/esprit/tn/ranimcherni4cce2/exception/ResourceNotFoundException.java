package esprit.tn.ranimcherni4cce2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(String.format("%s non trouvé(e) avec l'identifiant : %s", resource, id));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

