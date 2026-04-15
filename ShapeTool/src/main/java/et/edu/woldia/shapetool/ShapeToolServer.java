package et.edu.woldia.shapetool;

import jakarta.xml.ws.Endpoint;

/**
 * ShapeToolServer – bootstraps the JAX-WS endpoint using the built-in
 * HTTP server bundled with the JDK (no external servlet container needed).
 *
 * Run:  java -jar target/shapetool-1.0.0.jar
 * WSDL: http://localhost:8080/shapetool?wsdl
 */
public class ShapeToolServer {

    public static void main(String[] args) {
        String address = "http://localhost:8080/shapetool";
        Endpoint.publish(address, new ShapeToolImpl());
        System.out.println("=================================================");
        System.out.println("  ShapeTool SOAP Web Service is running.");
        System.out.println("  Endpoint : " + address);
        System.out.println("  WSDL     : " + address + "?wsdl");
        System.out.println("=================================================");
    }
}
