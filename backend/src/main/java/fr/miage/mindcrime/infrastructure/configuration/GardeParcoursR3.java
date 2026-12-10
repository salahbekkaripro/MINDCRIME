package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.enquetecommune.PortParcoursR3;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/** Conserve les parcours autonomes tout en empêchant leur emploi sur une partie liée R3. */
@Configuration
public class GardeParcoursR3 implements WebMvcConfigurer, HandlerInterceptor {
    private static final Pattern PARTIE=Pattern.compile("/api/v1/(parties|enquetes-jeu)/([^/]+)(?:/(.*))?");
    private static final Set<String> D2=Set.of("referentiel","temoignages","contradictions","presences-parmi","contraintes","explications");
    private final PortParcoursR3 parcours;
    public GardeParcoursR3(PortParcoursR3 parcours) {this.parcours=parcours;}
    public void addInterceptors(InterceptorRegistry registry) {registry.addInterceptor(this).addPathPatterns("/api/v1/parties/**","/api/v1/enquetes-jeu/**");}
    public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) {
        var m=PARTIE.matcher(request.getRequestURI());
        if(!m.matches())return true;
        UUID id;
        try{id=UUID.fromString(m.group(2));}catch(IllegalArgumentException ex){return true;}
        if(!parcours.estLiee(id))return true;
        String suffixe=m.group(3)==null?"":m.group(3).split("/")[0];
        if(m.group(1).equals("enquetes-jeu") || !D2.contains(suffixe))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Ressource inaccessible.");
        if(request.getMethod().equals("POST") && parcours.mode(id)==PortParcoursR3.Mode.ALIBI
                && Set.of("temoignages","presences-parmi").contains(suffixe))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Les réponses du mode Alibi passent par son interrogatoire.");
        return true;
    }
}
