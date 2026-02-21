package at.tugraz.oop2.mock;

import lombok.Getter;
import lombok.ToString;

import java.util.*;

@Getter
@ToString
public class OsmData {

    private final Map<Long, OsmNode> nodes = new HashMap<>();
    private final Map<Long, OsmWay> ways = new HashMap<>();
    private final Map<Long, OsmRelation> relations = new HashMap<>();
    private final Map<Long, OsmWay> highways = new HashMap<>();

    public void addNode(OsmNode node) {
        nodes.put(node.getId(), node);
    }

    public void addWay(OsmWay way) {
        ways.put(way.getId(), way);

        if (way.getTags().containsKey("highway")) {
            highways.put(way.getId(), way);
        }
    }

    public void addRelation(OsmRelation relation) {
        relations.put(relation.getId(), relation);
    }

    /***
     * counting nodes ways and relatiosn that are not referenced.
     * for nodes chack if referenced in ways and relation
     * for ways check references in relations
     * for lrelations check self reference
     */
    public long getTotalNodeCount() {
        return nodes.size();
    }

    public long getUnreferencedNodeCount() {
        Set<Long> referencedNodeIds = new HashSet<>();

        // nodes referenced by ways
        for (OsmWay way : ways.values()) {
            for (Long ref : way.getNodeRefs()) {
                if (nodes.containsKey(ref)) {
                    referencedNodeIds.add(ref);
                }
            }
        }

        // nodes referenced by relations
        for (OsmRelation relation : relations.values()) {
            for (OsmRelation.Member member : relation.getMembers()) {
                String type = member.getType().toLowerCase(Locale.ROOT);
                long ref = member.getRef();
                if ("node".equals(type) && nodes.containsKey(ref)) {
                    referencedNodeIds.add(ref);
                }
            }
        }

        long count = 0;
        for (Long nodeId : nodes.keySet()) {
            if (!referencedNodeIds.contains(nodeId)) {
                count++;
            }
        }
        return count;
    }

    public long getTotalWayCount() {
        return ways.size();
    }

    public long getUnreferencedWayCount() {
        Set<Long> referencedWayIds = new HashSet<>();

        for (OsmRelation relation : relations.values()) {
            for (OsmRelation.Member member : relation.getMembers()) {
                String type = member.getType().toLowerCase(Locale.ROOT);
                long ref = member.getRef();
                if ("way".equals(type) && ways.containsKey(ref)) {
                    referencedWayIds.add(ref);
                }
            }
        }

        long count = 0;
        for (Long wayId : ways.keySet()) {
            if (!referencedWayIds.contains(wayId)) {
                count++;
            }
        }
        return count;
    }

    public long getTotalRelationCount() {
        return relations.size();
    }

    public long getUnreferencedRelationCount() {
        Set<Long> referencedRelationIds = new HashSet<>();

        for (OsmRelation relation : relations.values()) {
            long thisId = relation.getId();
            for (OsmRelation.Member member : relation.getMembers()) {
                String type = member.getType().toLowerCase(Locale.ROOT);
                long ref = member.getRef();
                if ("relation".equals(type)
                        && ref != thisId
                        && relations.containsKey(ref)) {
                    referencedRelationIds.add(ref);
                }
            }
        }

        long count = 0;
        for (Long relationId : relations.keySet()) {
            if (!referencedRelationIds.contains(relationId)) {
                count++;
            }
        }
        return count;
    }
}
