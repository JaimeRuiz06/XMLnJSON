package actividad3_1;

// Parsing DOM y visualización de documento DOM generado
import java.io.File;
import java.io.PrintStream;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.NamedNodeMap;
import org.xml.sax.SAXException;

public class DOMParser {

    private static final String INDENT_NIVEL = "  ";

    public static void muestraNodo(Node nodo, int nivel, PrintStream ps) {
        if (nodo.getNodeType() == Node.TEXT_NODE) {
            String text = nodo.getNodeValue();
            if (text.trim().isEmpty()) return;
        }

        for (int i = 0; i < nivel; i++) {
            ps.print(INDENT_NIVEL);
        }

        switch (nodo.getNodeType()) {
            case Node.DOCUMENT_NODE:
                Document doc = (Document) nodo;
                ps.println("Documento DOM, versión: " + doc.getXmlVersion()
                        + ", codificación: " + doc.getXmlEncoding());
                break;

            case Node.ELEMENT_NODE:
                ps.print("<" + nodo.getNodeName());
                NamedNodeMap listaAtr = nodo.getAttributes();
                for (int i = 0; i < listaAtr.getLength(); i++) {
                    Node atr = listaAtr.item(i);
                    ps.print(" @" + atr.getNodeName() + "[" + atr.getNodeValue() + "]");
                }
                ps.println(">");
                break;

            case Node.TEXT_NODE:
                ps.println(nodo.getNodeName() + "[" + nodo.getNodeValue() + "]");
                break;

            default:
                ps.println("(nodo de tipo: " + nodo.getNodeType() + ")");
        }

        NodeList nodosHijos = nodo.getChildNodes();
        for (int i = 0; i < nodosHijos.getLength(); i++) {
            muestraNodo(nodosHijos.item(i), nivel + 1, ps);
        }
    }

    public static void main(String[] args) {

        try {
            // === ARCHIVO XML POR DEFECTO ===
            // Se asume que el XML está en el mismo paquete (src/actividad3_1)
            String nombreXML = "clientes2.xml"; // Tu XML

            // Ruta base del paquete (funciona en IntelliJ)
            String rutaBase = System.getProperty("user.dir") + "/src/actividad3_1/";
            File archivoXML = new File(rutaBase + nombreXML);

            if (!archivoXML.exists()) {
                System.err.println("❌ No se encontró el archivo: " + archivoXML.getAbsolutePath());
                return;
            }

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setIgnoringComments(true);
            dbf.setIgnoringElementContentWhitespace(true);

            DocumentBuilder db = dbf.newDocumentBuilder();
            Document domDoc = db.parse(archivoXML);

            // === CREAR FICHERO DE SALIDA ===
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
            String fechaHora = sdf.format(new Date());
            String nombreSalida = "parsing_dom_" + fechaHora + ".txt";

            File salida = new File(rutaBase + nombreSalida);

            try (PrintStream ps = new PrintStream(salida)) {
                muestraNodo(domDoc, 0, ps);
                System.out.println("✅ Salida escrita en: " + salida.getAbsolutePath());
            }

        } catch (FileNotFoundException | ParserConfigurationException | SAXException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}