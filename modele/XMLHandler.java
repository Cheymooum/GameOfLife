package modele;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class XMLHandler {

    public static void saveToXML(Environnement env, String filePath) throws Exception {
        DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
        Document document = documentBuilder.newDocument();

        Element root = document.createElement("Environment");
        document.appendChild(root);

        for (int i = 0; i < env.getSizeX(); i++) {
            for (int j = 0; j < env.getSizeY(); j++) {
                Element cell = document.createElement("Cell");
                cell.setAttribute("x", String.valueOf(i));
                cell.setAttribute("y", String.valueOf(j));
                cell.setAttribute("state", String.valueOf(env.getState(i, j)));
                root.appendChild(cell);
            }
        }

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource domSource = new DOMSource(document);
        StreamResult streamResult = new StreamResult(new File(filePath));
        transformer.transform(domSource, streamResult);
    }

    public static void loadFromXML(Environnement env, String filePath) throws Exception {
        File xmlFile = new File(filePath);
        if (!xmlFile.exists()) {
            throw new Exception("Fichier introuvable.");
        }

        DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
        Document document = documentBuilder.parse(xmlFile);

        NodeList cellNodes = document.getElementsByTagName("Cell");

        for (int i = 0; i < cellNodes.getLength(); i++) {
            Node node = cellNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                int x = Integer.parseInt(element.getAttribute("x"));
                int y = Integer.parseInt(element.getAttribute("y"));
                boolean state = Boolean.parseBoolean(element.getAttribute("state"));

                env.getCase(x, y).setState(state);
                env.getCase(x, y).setStateNext(state);
            }
        }
    }
}
