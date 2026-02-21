package at.tugraz.oop2;

import at.tugraz.oop2.mock.OsmData;
import at.tugraz.oop2.mock.OsmNode;
import at.tugraz.oop2.mock.OsmRelation;
import at.tugraz.oop2.mock.OsmWay;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;

@Slf4j
@RequiredArgsConstructor
public class OsmLoader {

    private final OsmData repository;

    public void load(File osmFile) {
        try {
            // Initialize a DocumentBuilderFactory instance to configure and obtain a parser
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();

            // Create a new DocumentBuilder instance that parses XML and produces DOM objects
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            Document doc = dBuilder.parse(osmFile);

            // Normalize the XML structure; this is optional but recommended
            // It ensures that the document structure is in a standard format
            doc.getDocumentElement().normalize();


            Element root = doc.getDocumentElement();

            NodeList childNodes = root.getChildNodes();
            int len = childNodes.getLength(); // Only access this once for performance !!

            for (int i = 0; i < len; i++) {
                Node node = childNodes.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element element = (Element) node;
                String name = element.getNodeName();
                switch (name) {
                    case "node":
                        parseNode(element);
                        break;
                    case "way":
                        parseWay(element);
                        break;
                    case "relation":
                        parseRelation(element);
                        break;
                    default:
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void parseNode(Element element) {

        long id = Long.parseLong(element.getAttribute("id"));
        double lon = Double.parseDouble(element.getAttribute("lon"));
        double lat = Double.parseDouble(element.getAttribute("lat"));

        OsmNode node = new OsmNode();
        node.setId(id);
        node.setLon(lon);
        node.setLat(lat);

        NodeList childNodes = element.getChildNodes();
        int len = childNodes.getLength();

        for (int i = 0; i < len; i++) {
            Node childNode = childNodes.item(i);
            if (childNode.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }

            Element child = (Element) childNode;
            if ("tag".equals(child.getNodeName())) {
                node.getTags().put(child.getAttribute("k"), child.getAttribute("v"));
            }
        }

        repository.addNode(node);
    }

    private void parseWay(Element element) {

        long id = Long.parseLong(element.getAttribute("id"));

        OsmWay way = new OsmWay();
        way.setId(id);

        NodeList childNodes = element.getChildNodes();
        int len = childNodes.getLength();

        for (int i = 0; i < len; i++) {
            Node childNode = childNodes.item(i);
            if (childNode.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }

            Element child = (Element) childNode;
            String name = child.getNodeName();

            if ("nd".equals(name)) {
                long ref = Long.parseLong(child.getAttribute("ref"));

                if (repository.getNodes().containsKey(ref)) {
                    way.getNodeRefs().add(ref);
                }
            } else if ("tag".equals(name)) {
                way.getTags().put(child.getAttribute("k"), child.getAttribute("v"));
            }
        }

        repository.addWay(way);
    }

    private void parseRelation(Element element) {

        long id = Long.parseLong(element.getAttribute("id"));

        OsmRelation relation = new OsmRelation();
        relation.setId(id);

        NodeList childNodes = element.getChildNodes();
        int len = childNodes.getLength();

        for (int i = 0; i < len; i++) {
            Node childNode = childNodes.item(i);
            if (childNode.getNodeType() != Node.ELEMENT_NODE) continue;

            Element child = (Element) childNode;
            String name = child.getNodeName();

            if ("member".equals(name)) {
                OsmRelation.Member m = new OsmRelation.Member();
                m.setType(child.getAttribute("type"));   // "way" / "node" / "relation"
                m.setRef(Long.parseLong(child.getAttribute("ref")));
                m.setRole(child.getAttribute("role"));   // "outer", "inner"
                relation.getMembers().add(m);
            } else if ("tag".equals(name)) {
                relation.getTags().put(child.getAttribute("k"), child.getAttribute("v"));
            }
        }

        repository.addRelation(relation);
    }
}
