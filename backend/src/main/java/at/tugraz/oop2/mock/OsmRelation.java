package at.tugraz.oop2.mock;

import lombok.Data;

import java.util.*;

@Data
public class OsmRelation {

    @Data
    public static class Member {

        private String type; // nodes, ways, and/or relations
        private long ref;
        private String role;
    }

    private long id;
    private List<Member> members = new ArrayList<>();
    private Map<String, String> tags = new HashMap<>();
}
