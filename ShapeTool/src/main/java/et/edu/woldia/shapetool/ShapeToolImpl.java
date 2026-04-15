package et.edu.woldia.shapetool;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import jakarta.xml.ws.soap.SOAPFaultException;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import javax.xml.namespace.QName;

/**
 * ShapeToolImpl – SOAP web service that calculates areas of geometric shapes.
 *
 * Contract-first design: XSD and WSDL are in src/main/resources.
 * This class is the runtime implementation; JAX-WS publishes it via
 * the built-in JDK HTTP server (no Tomcat/Jetty needed).
 *
 * Messaging style: document/literal (SOAPBinding annotation below).
 *
 * Formulas:
 *   Circle        : π × r²
 *   Square        : side²
 *   Rectangle     : length × width
 *   Parallelogram : base × height
 *   Triangle      : ½ × base × height
 */
@WebService(
    serviceName     = "ShapeToolService",
    portName        = "ShapeToolPort",
    targetNamespace = "http://shapetool.woldia.edu.et/"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class ShapeToolImpl {

    private static final String NS = "http://shapetool.woldia.edu.et/";

    // ------------------------------------------------------------------ //
    //  circleArea  –  A = π × r²                                          //
    // ------------------------------------------------------------------ //
    @WebMethod(operationName = "circleArea")
    @WebResult(name = "area", targetNamespace = NS)
    public double circleArea(
            @WebParam(name = "radius", targetNamespace = NS) double radius) {
        validate("radius", radius);
        return Math.PI * radius * radius;
    }

    // ------------------------------------------------------------------ //
    //  squareArea  –  A = side²                                           //
    // ------------------------------------------------------------------ //
    @WebMethod(operationName = "squareArea")
    @WebResult(name = "area", targetNamespace = NS)
    public double squareArea(
            @WebParam(name = "side", targetNamespace = NS) double side) {
        validate("side", side);
        return side * side;
    }

    // ------------------------------------------------------------------ //
    //  rectangleArea  –  A = length × width                               //
    // ------------------------------------------------------------------ //
    @WebMethod(operationName = "rectangleArea")
    @WebResult(name = "area", targetNamespace = NS)
    public double rectangleArea(
            @WebParam(name = "length", targetNamespace = NS) double length,
            @WebParam(name = "width",  targetNamespace = NS) double width) {
        validate("length", length);
        validate("width",  width);
        return length * width;
    }

    // ------------------------------------------------------------------ //
    //  parallelogramArea  –  A = base × height                            //
    // ------------------------------------------------------------------ //
    @WebMethod(operationName = "parallelogramArea")
    @WebResult(name = "area", targetNamespace = NS)
    public double parallelogramArea(
            @WebParam(name = "base",   targetNamespace = NS) double base,
            @WebParam(name = "height", targetNamespace = NS) double height) {
        validate("base",   base);
        validate("height", height);
        return base * height;
    }

    // ------------------------------------------------------------------ //
    //  triangleArea  –  A = ½ × base × height                            //
    // ------------------------------------------------------------------ //
    @WebMethod(operationName = "triangleArea")
    @WebResult(name = "area", targetNamespace = NS)
    public double triangleArea(
            @WebParam(name = "base",   targetNamespace = NS) double base,
            @WebParam(name = "height", targetNamespace = NS) double height) {
        validate("base",   base);
        validate("height", height);
        return 0.5 * base * height;
    }

    // ------------------------------------------------------------------ //
    //  Validation – throws SOAP Fault for non-positive values              //
    // ------------------------------------------------------------------ //
    private void validate(String paramName, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throwFault("INVALID_INPUT",
                "Parameter '" + paramName + "' must be a positive number. Received: " + value);
        }
    }

    private void throwFault(String code, String message) {
        try {
            SOAPFactory factory = SOAPFactory.newInstance();
            SOAPFault   fault   = factory.createFault();
            fault.setFaultCode(new QName(NS, code, "tns"));
            fault.setFaultString(message);
            throw new SOAPFaultException(fault);
        } catch (SOAPFaultException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create SOAP Fault: " + e.getMessage(), e);
        }
    }
}
