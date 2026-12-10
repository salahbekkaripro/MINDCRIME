package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.enquetecommune.PortParcoursR3;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Une route autonome publique ne doit pas contourner les droits du parcours commun. */
@Component
public class AccesParcoursAutonome {
    private final PortParcoursR3 parcours;
    public AccesParcoursAutonome(PortParcoursR3 parcours) { this.parcours=parcours; }
    public void verifier(String id) {
        UUID uuid;
        try { uuid=UUID.fromString(id); }
        catch(IllegalArgumentException ex) { return; }
        if(parcours.estLiee(uuid)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Ressource inaccessible.");
    }
}
