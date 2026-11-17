package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;

@Component
public class RapportFactory {
    private final RapportConsoleDecorator rapportConsole;

    public RapportFactory(RapportConsoleDecorator rapportConsole) {
        this.rapportConsole = rapportConsole;
    }

    public RapportIO creerRapport() {
        return rapportConsole;
    }
}
