package net;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Action {
        LOGIN, LOGOUT,
        LISTER_SALLES, AJOUTER_SALLE, MODIFIER_SALLE, SUPPRIMER_SALLE,
        LISTER_RESERVATIONS, RECHERCHER_RESERVATIONS, AJOUTER_RESERVATION,
        MODIFIER_RESERVATION, ANNULER_RESERVATION, SUPPRIMER_RESERVATION,
        STATISTIQUES
    }

    private final Action action;
    private final Object data;

    public Request(Action action, Object data) {
        this.action = action;
        this.data = data;
    }

    public Action getAction() { return action; }
    public Object getData() { return data; }
}