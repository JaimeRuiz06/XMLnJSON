package actividad3_2;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class AnadirClienteDOM {

    public static void main(String[] args) {
        // 1️⃣ Comprobación de argumentos
        if (args.length < 1) {
            System.err.println("❌ Debe indicar el nombre del fichero XML como argumento.");
            return;
        }

        String nombreFichero = args[0];

        try {
            // 2️⃣ Preparar parser DOM
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setIgnoringComments(true);
            dbf.setIgnoringElementContentWhitespace(true);
            DocumentBuilder db = dbf.newDocumentBuilder();

            // 3️⃣ Cargar el documento XML
            Document doc = db.parse(new File(nombreFichero));
            Element raiz = doc.getDocumentElement();

            // 4️⃣ Comprobar que el documento tiene un único elemento <clientes>
            if (!"clientes".equals(raiz.getNodeName())) {
                System.err.println("❌ El documento XML debe tener un único elemento raíz <clientes>.");
                return;
            }

            // 5️⃣ Crear nuevo cliente
            Element nuevoCliente = doc.createElement("cliente");

            Element dni = doc.createElement("dni");
            dni.setTextContent("42356677D");

            Element apellidos = doc.createElement("apellidos");
            apellidos.setTextContent("Daniel Carbajal");

            Element cp = doc.createElement("cp");
            cp.setTextContent("28150");

            nuevoCliente.appendChild(dni);
            nuevoCliente.appendChild(apellidos);
            nuevoCliente.appendChild(cp);

            // 6️⃣ Insertar nuevo cliente al principio
            Node primerCliente = raiz.getFirstChild();
            raiz.insertBefore(nuevoCliente, primerCliente);

            // 7️⃣ Mostrar el resultado XML por consola usando Transformer
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

            transformer.transform(new DOMSource(doc), new StreamResult(System.out));

        } catch (org.xml.sax.SAXParseException e) {
            System.err.println("❌ Error: El fichero no es un XML bien formado.");
        } catch (Exception e) {
            System.err.println("❌ Error al procesar el fichero: " + e.getMessage());
        }
    }
}

