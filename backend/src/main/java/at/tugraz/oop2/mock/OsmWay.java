package at.tugraz.oop2.mock;

import lombok.Data;

import java.util.*;

@Data
public class OsmWay {

    private long id;
    private List<Long> nodeRefs = new ArrayList<>();
    private Map<String, String> tags = new HashMap<>();
}
