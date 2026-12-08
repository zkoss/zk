/* SchemaChecks.java

		Purpose:
				
		Description:
				
		History:
				Wed Dec  9 10:47:46 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.schema;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

// What ZkXsdTest and ZulXsdTest share: the source paths, schema and source parsing, and one baseline file read by key prefix.
final class SchemaChecks {
	private static final String RESOURCE_DIR = "zktest/src/test/resources/org/zkoss/zktest/zats/schema/";
	private static final String BASELINE = "schema-baseline.txt";

	private SchemaChecks() {
	}

	static Path zkDir() {
		String dir = System.getProperty("zktest.zkDir");
		if (dir == null)
			fail("zktest.zkDir is not set: run this test with ./gradlew testSchemaOnly from zktest");
		return Paths.get(dir);
	}

	static Path zkcmlDir() {
		String dir = System.getProperty("zktest.zkcmlDir");
		return dir != null && Files.isDirectory(Paths.get(dir)) ? Paths.get(dir) : null;
	}

	// The source a change edits, for checks against other source; the classpath copy is whichever zul jar the build resolved.
	static Path xsdPath(String name) {
		return zkDir().resolve("zul/src/main/resources/metainfo/xml/" + name);
	}

	static Schema compile(String name, List<String> errors) throws SAXException {
		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		factory.setErrorHandler(new ErrorHandler() {
			public void warning(SAXParseException e) {
			}

			public void error(SAXParseException e) throws SAXException {
				if (errors == null)
					throw e;
				errors.add(name + ":" + e.getLineNumber() + ": " + e.getMessage());
			}

			public void fatalError(SAXParseException e) throws SAXException {
				throw e;
			}
		});
		return factory.newSchema(xsdPath(name).toFile());
	}

	static Document parse(Path file) throws Exception {
		try (InputStream in = Files.newInputStream(file)) {
			return parse(in);
		}
	}

	static Document parse(InputStream in) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		return dbf.newDocumentBuilder().parse(in);
	}

	static List<Element> children(Element parent, String localName) {
		List<Element> result = new ArrayList<>();
		for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling())
			if (n instanceof Element && (localName == null || localName.equals(n.getLocalName())))
				result.add((Element) n);
		return result;
	}

	static Map<String, Element> globals(Document xsd, String localName) {
		Map<String, Element> result = new HashMap<>();
		for (Element el : children(xsd.getDocumentElement(), localName))
			result.put(el.getAttribute("name"), el);
		return result;
	}

	static String localPart(String qname) {
		return qname.substring(qname.indexOf(':') + 1);
	}

	static String stripComments(String src) {
		StringBuilder sb = new StringBuilder(src.length());
		for (int i = 0, n = src.length(); i < n; i++) {
			char c = src.charAt(i);
			if (c == '"' || c == '\'') {
				int j = i + 1;
				while (j < n && src.charAt(j) != c)
					j += src.charAt(j) == '\\' ? 2 : 1;
				sb.append(src, i, Math.min(j + 1, n));
				i = j;
			} else if (src.startsWith("//", i)) {
				while (i < n && src.charAt(i) != '\n')
					i++;
				sb.append('\n');
			} else if (src.startsWith("/*", i)) {
				int end = src.indexOf("*/", i + 2);
				i = end < 0 ? n : end + 1;
				sb.append(' ');
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	private static List<String> lines(String name) throws IOException {
		try (InputStream in = SchemaChecks.class.getResourceAsStream(name)) {
			if (in == null)
				fail(name + " is not on the test classpath");
			return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
					.map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).collect(Collectors.toList());
		}
	}

	// A by-design case is not listed anywhere: the checker derives it from the code that makes it so.
	static void assertMatchesBaseline(String check, Set<String> found, Predicate<String> inScope) throws IOException {
		Set<String> baseline = lines(BASELINE).stream().filter(l -> l.startsWith(check)).collect(Collectors.toCollection(TreeSet::new));
		List<String> added = found.stream().filter(k -> !baseline.contains(k)).collect(Collectors.toList());
		List<String> fixed = baseline.stream().filter(k -> inScope.test(k) && !found.contains(k)).collect(Collectors.toList());
		List<String> problems = new ArrayList<>();
		if (!added.isEmpty())
			problems.add(added.size() + " new mismatch(es); fix them:\n" + String.join("\n", added));
		if (!fixed.isEmpty())
			problems.add(fixed.size() + " baseline entr(ies) no longer found; delete it from the baseline "
					+ RESOURCE_DIR + BASELINE + ":\n" + String.join("\n", fixed));
		if (!problems.isEmpty())
			fail(String.join("\n\n", problems));
	}
}
