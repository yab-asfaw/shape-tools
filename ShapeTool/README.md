# ShapeTool SOAP Web Service

---

## Project Overview

ShapeTool is a contract-first SOAP web service that calculates the area of five geometric shapes. It is built with Java 17 and JAX-WS (Jakarta XML Web Services) and follows the **document/literal** messaging style.

---

## Project Structure

```
ShapeTool/
├── pom.xml                                          Maven build file
├── README.md                                        This document
├── src/
│   └── main/
│       ├── java/et/edu/woldia/shapetool/
│       │   ├── ShapeToolImpl.java                   Service implementation
│       │   └── ShapeToolServer.java                 Standalone server entry point
│       └── resources/
│           ├── shapetool.xsd                        XML Schema (contract)
│           └── shapetool.wsdl                       WSDL definition
└── soap-samples/
    ├── 01_circleArea_request.xml
    ├── 01_circleArea_response.xml
    ├── 02_squareArea_request.xml
    ├── 02_squareArea_response.xml
    ├── 03_rectangleArea_request.xml
    ├── 03_rectangleArea_response.xml
    ├── 04_parallelogramArea_request.xml
    ├── 04_parallelogramArea_response.xml
    ├── 05_triangleArea_request.xml
    ├── 05_triangleArea_response.xml
    └── 06_fault_negative_input.xml
```

---

## 1. XSD Design and Schema Structure

File: `src/main/resources/shapetool.xsd`  
Target namespace: `http://shapetool.woldia.edu.et/`

### Key Design Decisions

| Decision | Rationale |
|---|---|
| `elementFormDefault="qualified"` | All elements in instance documents must be namespace-qualified, avoiding ambiguity. |
| Custom `positiveDouble` simpleType | Restricts `xs:double` with `xs:minExclusive value="0"` so zero and negative values are rejected at the schema level. |
| Separate request/response elements per operation | Follows the document/literal wrapped pattern; each operation has its own named element, making the WSDL unambiguous. |
| `xs:double` for all measurements | Supports decimal precision required for real-world geometric calculations. |

### Shapes and Their Parameters

| Operation | Input Parameters | Formula |
|---|---|---|
| `circleArea` | `radius` | π × r² |
| `squareArea` | `side` | side² |
| `rectangleArea` | `length`, `width` | length × width |
| `parallelogramArea` | `base`, `height` | base × height |
| `triangleArea` | `base`, `height` | ½ × base × height |

---

## 2. WSDL Definition

File: `src/main/resources/shapetool.wsdl`

The WSDL is structured in four sections:

1. **types** – imports `shapetool.xsd` to reuse the schema definitions.
2. **message** – one input and one output message per operation (10 messages total).
3. **portType** – abstract interface listing all five operations.
4. **binding** – concrete binding using `soap:binding style="document"` and `use="literal"` for every operation, conforming to the WS-I Basic Profile.
5. **service** – declares the endpoint at `http://localhost:8080/shapetool`.

### Why document/literal?

- Interoperable across all major SOAP toolkits.
- The message body is a single XML element that can be validated directly against the XSD.
- Preferred by WS-I Basic Profile 1.1.

---

## 3. Implementation

### ShapeToolImpl.java

- Annotated with `@WebService` pointing to the generated SEI and the WSDL location.
- Each method validates its parameters before computing the result.
- Invalid input (zero, negative, NaN, Infinity) triggers `throwFault()`, which constructs a `SOAPFaultException` with a custom fault code (`tns:INVALID_INPUT`) and a descriptive message.

### ShapeToolServer.java

- Uses `jakarta.xml.ws.Endpoint.publish()` to host the service on the built-in JDK HTTP server.
- No external servlet container (Tomcat, Jetty) is required.

---

## 4. Validation Strategy

Validation is applied at two layers:

| Layer | Mechanism | What it catches |
|---|---|---|
| Schema (XSD) | `positiveDouble` restriction (`minExclusive=0`) | Negative numbers and zero in well-formed XML |
| Service (Java) | `validate()` helper in `ShapeToolImpl` | NaN, Infinity, and any value ≤ 0 that bypasses schema validation |

When validation fails the service returns a standard SOAP Fault:

```xml
<soapenv:Fault>
    <faultcode>tns:INVALID_INPUT</faultcode>
    <faultstring>Parameter 'radius' must be a positive number. Received: -5.0</faultstring>
</soapenv:Fault>
```

---

## 5. Build and Run

### Prerequisites

- Java 17+
- Maven 3.8+

### Build

```bash
cd ShapeTool
mvn clean package
```

### Run

```bash
java -jar target/shapetool-1.0.0.jar
```

The service starts at `http://localhost:8080/shapetool`.  
Retrieve the live WSDL at `http://localhost:8080/shapetool?wsdl`.

---

## 6. Testing with SoapUI

1. Open SoapUI → **File → New SOAP Project**.
2. Set the WSDL URL to `http://localhost:8080/shapetool?wsdl`.
3. SoapUI auto-generates request stubs for all five operations.
4. Paste the sample XML from `soap-samples/` or enter your own values.
5. Click **Send** and verify the response.

### Testing with Postman

1. **New Request → POST** → URL: `http://localhost:8080/shapetool`
2. Headers: `Content-Type: text/xml`, `SOAPAction: circleArea`
3. Body → **raw (XML)** → paste the request from `soap-samples/01_circleArea_request.xml`.

---

## 7. Sample Results

| Operation | Input | Expected Area |
|---|---|---|
| circleArea | radius = 7 | 153.938 |
| squareArea | side = 5 | 25.0 |
| rectangleArea | length = 8, width = 3.5 | 28.0 |
| parallelogramArea | base = 10, height = 4 | 40.0 |
| triangleArea | base = 6, height = 9 | 27.0 |

---

## 8. Namespace

All elements belong to the target namespace `http://shapetool.woldia.edu.et/` (prefix `tns`).  
Using a dedicated namespace prevents element name collisions when the service is integrated with other XML-based systems and is required by the SOAP specification.

---
