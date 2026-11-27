package model;

import java.io.Serializable;
import java.util.LinkedHashMap;

public class Statistiques implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LinkedHashMap<String, Integer> indicateurs = new LinkedHashMap<>();
    private final LinkedHashMap<String, Integer> parSalle = new LinkedHashMap<>();

    public LinkedHashMap<String, Integer> getIndicateurs() { return indicateurs; }
    public LinkedHashMap<String, Integer> getParSalle() { return parSalle; }
}