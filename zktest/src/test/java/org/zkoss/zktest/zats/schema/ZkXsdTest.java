/* ZkXsdTest.java

		Purpose:
				
		Description:
				
		History:
				Wed Dec  9 10:47:46 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.schema;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.zkoss.zktest.zats.schema.SchemaChecks.assertMatchesBaseline;
import static org.zkoss.zktest.zats.schema.SchemaChecks.children;
import static org.zkoss.zktest.zats.schema.SchemaChecks.compile;
import static org.zkoss.zktest.zats.schema.SchemaChecks.globals;
import static org.zkoss.zktest.zats.schema.SchemaChecks.localPart;
import static org.zkoss.zktest.zats.schema.SchemaChecks.parse;
import static org.zkoss.zktest.zats.schema.SchemaChecks.stripComments;
import static org.zkoss.zktest.zats.schema.SchemaChecks.xsdPath;
import static org.zkoss.zktest.zats.schema.SchemaChecks.zkDir;
import static org.zkoss.zktest.zats.schema.SchemaChecks.zkcmlDir;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.Validator;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

@Tag("SchemaOnly")
public class ZkXsdTest {
	private static final String ZK_CONFIG_NS = "http://www.zkoss.org/2005/zk/config";
	private static final Set<String> SKIPPED_DIRS = Set.of("build", "bin", "out", "node_modules", "debug");

	@Test
	public void zkXsdCompiles() throws Exception {
		List<String> errors = new ArrayList<>();
		compile("zk.xsd", errors);
		assertTrue(errors.isEmpty(), "schema errors:\n" + String.join("\n", errors));
	}

	@Test
	public void zkXsdMatchesConfigParser() throws Exception {
		Set<String> declared = childPairs(parse(xsdPath("zk.xsd")));
		ConfigParserReads reads = new ConfigParserReads(zkDir().resolve("zk/src/main/java/org/zkoss/zk"));
		Set<String> read = reads.pairs();
		Set<String> found = new TreeSet<>();
		for (String pair : read)
			if (!declared.contains(pair) && !reads.compatibilityPairs(declared).contains(pair))
				found.add("zkxsd.missing-element " + pair);
		for (String pair : declared)
			if (!read.contains(pair))
				found.add("zkxsd.stale-element " + pair);
		assertMatchesBaseline("zkxsd.", found, key -> true);
	}

	@Test
	public void zkXmlInstancesValidate() throws Exception {
		Schema schema = compile("zk.xsd", null);
		Set<String> found = new TreeSet<>();
		Map<String, Path> repos = new LinkedHashMap<>();
		repos.put("zk", zkDir());
		if (zkcmlDir() != null)
			repos.put("zkcml", zkcmlDir());
		for (Map.Entry<String, Path> repo : repos.entrySet())
			for (Path file : webInfZkXmls(repo.getValue()))
				validateInstance(schema, repo.getKey() + ":"
						+ repo.getValue().relativize(file).toString().replace('\\', '/'), file, found);
		assertMatchesBaseline("instance.", found, key -> zkcmlDir() != null || !key.startsWith("instance.invalid zkcml:"));
	}

	private static Set<String> childPairs(Document xsd) {
		Set<String> pairs = new TreeSet<>();
		for (Map.Entry<String, Element> global : globals(xsd, "element").entrySet())
			collectChildren(global.getKey(), global.getValue(), pairs, true);
		return pairs;
	}

	private static void collectChildren(String parent, Element node, Set<String> pairs, boolean top) {
		for (Element child : children(node, null)) {
			if ("element".equals(child.getLocalName()) && !top) {
				pairs.add(parent + "/" + (child.hasAttribute("ref") ? localPart(child.getAttribute("ref")) : child.getAttribute("name")));
				continue;
			}
			collectChildren(parent, child, pairs, false);
		}
	}

	// ConfigParser lists the zk.xml elements it reads nowhere but in its code, so they are taken from its source.
	private static final class ConfigParserReads {
		private static final Pattern METHOD = Pattern.compile(
				"(?:public|protected|private)[\\w\\s<>,?\\[\\]]*?\\s(\\w+)\\s*\\(([^)]*)\\)\\s*(?:throws\\s+[\\w.,\\s]+?)?\\s*\\{");
		private static final Pattern STEP = Pattern.compile(String.join("|",
				"(?<bv>\\w+)\\s*=\\s*(?:\\(\\s*\\w+\\s*\\)\\s*)?(?<br>\\w+)\\.getElements?\\(\\s*\"(?<bn>[\\w-]+)\"\\s*\\)",
				"for\\s*\\(\\s*(?:final\\s+)?[\\w<>]+\\s+(?<fv>\\w+)\\s*:\\s*(?<fr>\\w+)\\.getElements\\(\\s*\"(?<fn>[\\w-]+)\"\\s*\\)",
				"(?<av>\\w+)\\s*=\\s*(?:\\(\\s*\\w+\\s*\\)\\s*)?(?<ar>\\w+)\\.(?:next|iterator)\\(\\s*\\)",
				"(?<rr>\\w+)\\.(?:getElementValue|getElements?)\\(\\s*\"(?<rn>[\\w-]+)\"",
				"(?<![\\w.])(?:IDOMs\\.)?(?:getRequiredElementValue|parseInteger|parseClass)\\(\\s*(?:\\(\\s*Element\\s*\\)\\s*)?(?<hr>\\w+)(?:\\.next\\(\\s*\\))?\\s*,\\s*\"(?<hn>[\\w-]+)\"",
				"parseParams\\(\\s*(?<pr>\\w+)\\s*,\\s*\"(?<p1>[\\w-]+)\"\\s*,\\s*\"(?<p2>[\\w-]+)\"\\s*,\\s*\"(?<p3>[\\w-]+)\"",
				"(?<![\\w.])(?!(?:if|for|while|switch|catch|synchronized|return|new)\\b)(?:(?<cq>Devices|Interpreters)\\.)?(?<cm>\\w+)\\s*\\((?<ca>[^()]*(?:\\([^()]*\\)[^()]*)*)\\)"));
		private static final Pattern BRANCH = Pattern.compile("\"([\\w-]+)\"\\.equals\\(elnm\\)");

		private final Map<String, List<String[]>> _methods = new HashMap<>(); // Class.name -> [params, body]
		private final Set<String> _pairs = new TreeSet<>();
		private final Set<String> _direct = new HashSet<>();
		private final Set<String> _compat = new HashSet<>();
		private final Map<String, Set<String>> _helperCompat = new HashMap<>(); // pair -> the same child under another caller
		private final Set<String> _visited = new HashSet<>();
		private final Map<String, String> _parserOf = new HashMap<>(); // Class.name -> the element it alone parses
		private final Map<String, Set<String>> _callers = new HashMap<>(); // Class.name -> the elements whose branch calls it
		private String _branch;
		private boolean _inCompat;
		private Set<String> _otherCallers = Set.of();

		ConfigParserReads(Path zkSrc) throws IOException {
			load("ConfigParser", zkSrc.resolve("ui/sys/ConfigParser.java"));
			load("Devices", zkSrc.resolve("device/Devices.java"));
			load("Interpreters", zkSrc.resolve("scripting/Interpreters.java"));
		}

		Set<String> pairs() {
			String parse = _methods.get("ConfigParser.parse").stream()
					.filter(m -> m[0].matches("\\s*Element\\s+root\\s*,.*")).findFirst()
					.orElseThrow(() -> new IllegalStateException("ConfigParser.parse(Element root, ...) not found"))[1];
			Matcher m = BRANCH.matcher(parse);
			List<int[]> branches = new ArrayList<>();
			List<List<String>> names = new ArrayList<>();
			while (m.find()) {
				int last = branches.size() - 1;
				if (last >= 0 && "||".equals(parse.substring(branches.get(last)[1], m.start()).trim())) {
					names.get(last).add(m.group(1));
					branches.get(last)[1] = m.end();
				} else {
					names.add(new ArrayList<>(List.of(m.group(1))));
					branches.add(new int[] {m.start(), m.end()});
				}
			}
			if (names.isEmpty())
				throw new IllegalStateException("no \"name\".equals(elnm) branch in ConfigParser.parse");
			List<String> bodies = new ArrayList<>();
			for (int i = 0; i < names.size(); i++) {
				String body = parse.substring(branches.get(i)[1], i + 1 < names.size() ? branches.get(i + 1)[0] : parse.length());
				bodies.add(body);
				String parser = soleCall(body);
				if (parser != null && names.get(i).size() == 1)
					_parserOf.put(parser, names.get(i).get(0));
				for (String method : directCalls(body))
					_callers.computeIfAbsent(method, k -> new HashSet<>()).addAll(names.get(i));
			}
			for (int i = 0; i < names.size(); i++) {
				if (bodies.get(i).replaceAll("\\s", "").startsWith(")continue;"))
					continue; // skipped in an application's zk.xml (config-name, depends)
				for (String name : names.get(i)) {
					_pairs.add("zk/" + name);
					_branch = name;
					Map<String, String> vars = new HashMap<>();
					vars.put("el", name);
					analyze("ConfigParser", bodies.get(i), vars);
				}
			}
			return _pairs;
		}

		// Read under one element only through a method another element's branch calls: alone (desktop-config through
		// parseClientConfig, 2.4), or once zk.xsd declares the child there (device-config's parseTimeoutURI, session-config).
		Set<String> compatibilityPairs(Set<String> declared) {
			Set<String> result = new TreeSet<>(_compat);
			for (Map.Entry<String, Set<String>> pair : _helperCompat.entrySet())
				if (pair.getValue().stream().anyMatch(declared::contains))
					result.add(pair.getKey());
			result.removeAll(_direct);
			return result;
		}

		// The one method a branch hands its element to, reading nothing itself; null otherwise.
		private String soleCall(String body) {
			Matcher m = STEP.matcher(body);
			while (m.find())
				if (m.group("cm") == null)
					return null;
			Set<String> calls = directCalls(body);
			return calls.size() == 1 ? calls.iterator().next() : null;
		}

		private Set<String> directCalls(String body) {
			Set<String> calls = new HashSet<>();
			Matcher m = STEP.matcher(body);
			while (m.find()) {
				if (m.group("cm") == null)
					continue;
				String method = (m.group("cq") != null ? m.group("cq") : "ConfigParser") + "." + m.group("cm");
				if (_methods.containsKey(method))
					calls.add(method);
			}
			return calls;
		}

		private void add(String parent, String child) {
			String pair = parent + "/" + child;
			_pairs.add(pair);
			if (_inCompat && parent.equals(_branch))
				_compat.add(pair);
			else if (!_otherCallers.isEmpty() && parent.equals(_branch))
				for (String other : _otherCallers)
					_helperCompat.computeIfAbsent(pair, k -> new HashSet<>()).add(other + "/" + child);
			else
				_direct.add(pair);
		}

		private void load(String cls, Path file) throws IOException {
			String src = stripComments(Files.readString(file));
			Matcher m = METHOD.matcher(src);
			while (m.find()) {
				int open = m.end() - 1;
				int close = matchBrace(src, open);
				_methods.computeIfAbsent(cls + "." + m.group(1), k -> new ArrayList<>())
						.add(new String[] {m.group(2), src.substring(open + 1, close)});
			}
		}

		private void analyze(String cls, String body, Map<String, String> vars) {
			Matcher m = STEP.matcher(body);
			while (m.find()) {
				if (m.group("bv") != null) {
					add(element(vars, m.group("br"), m.group()), m.group("bn"));
					vars.put(m.group("bv"), m.group("bn"));
				} else if (m.group("fv") != null) {
					add(element(vars, m.group("fr"), m.group()), m.group("fn"));
					vars.put(m.group("fv"), m.group("fn"));
				} else if (m.group("av") != null) {
					if (vars.containsKey(m.group("ar")))
						vars.put(m.group("av"), vars.get(m.group("ar")));
				} else if (m.group("rr") != null) {
					add(element(vars, m.group("rr"), m.group()), m.group("rn"));
				} else if (m.group("hr") != null) {
					add(element(vars, m.group("hr"), m.group()), m.group("hn"));
				} else if (m.group("pr") != null) {
					add(element(vars, m.group("pr"), m.group()), m.group("p1"));
					add(m.group("p1"), m.group("p2"));
					add(m.group("p1"), m.group("p3"));
				} else {
					call(m.group("cq") != null ? m.group("cq") : cls, m.group("cm"), m.group("ca"), vars);
				}
			}
		}

		private void call(String cls, String name, String args, Map<String, String> vars) {
			List<String[]> overloads = _methods.get(cls + "." + name);
			if (overloads == null)
				return;
			String[] actual = args.trim().isEmpty() ? new String[0] : args.split(",");
			for (String[] method : overloads) {
				String[] formal = method[0].trim().isEmpty() ? new String[0] : method[0].split(",");
				if (formal.length != actual.length)
					continue;
				Map<String, String> bound = new HashMap<>();
				for (int i = 0; i < formal.length; i++) {
					String[] decl = formal[i].trim().split("\\s+");
					String arg = actual[i].replaceAll("\\(\\s*\\w+\\s*\\)|\\.next\\(\\s*\\)", "").trim();
					if (decl.length >= 2 && "Element".equals(decl[decl.length - 2]) && vars.containsKey(arg))
						bound.put(decl[decl.length - 1], vars.get(arg));
				}
				if (!bound.isEmpty() && _visited.add(cls + "." + name + bound)) {
					String owner = _parserOf.get(cls + "." + name);
					boolean compat = !_inCompat && owner != null && !owner.equals(_branch);
					Set<String> outer = _otherCallers;
					if (!_inCompat && owner == null && _otherCallers.isEmpty()) {
						Set<String> others = new HashSet<>(_callers.getOrDefault(cls + "." + name, Set.of()));
						others.remove(_branch);
						_otherCallers = others;
					}
					_inCompat |= compat;
					analyze(cls, method[1], bound);
					_inCompat &= !compat;
					_otherCallers = outer;
				}
			}
		}

		private static String element(Map<String, String> vars, String var, String code) {
			String el = vars.get(var);
			if (el == null)
				throw new IllegalStateException("cannot tell which zk.xml element " + var + " is in: " + code);
			return el;
		}

		private static int matchBrace(String src, int open) {
			int depth = 0;
			for (int i = open, n = src.length(); i < n; i++) {
				char c = src.charAt(i);
				if (c == '"' || c == '\'') {
					int j = i + 1;
					while (j < n && src.charAt(j) != c)
						j += src.charAt(j) == '\\' ? 2 : 1;
					i = j;
				} else if (c == '{') {
					depth++;
				} else if (c == '}' && --depth == 0) {
					return i;
				}
			}
			throw new IllegalStateException("unbalanced braces");
		}
	}

	private static List<Path> webInfZkXmls(Path repo) throws IOException {
		List<Path> files = new ArrayList<>();
		Files.walkFileTree(repo, new SimpleFileVisitor<>() {
			public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
				String name = dir.getFileName().toString();
				return !dir.equals(repo) && (SKIPPED_DIRS.contains(name) || name.startsWith("."))
						? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
			}

			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				if ("zk.xml".equals(file.getFileName().toString()) && "WEB-INF".equals(file.getParent().getFileName().toString()))
					files.add(file);
				return FileVisitResult.CONTINUE;
			}
		});
		Collections.sort(files);
		return files;
	}

	private static void validateInstance(Schema schema, String id, Path file, Set<String> found) throws Exception {
		Document doc = parse(file);
		toConfigNamespace(doc, doc.getDocumentElement());
		Validator validator = schema.newValidator();
		validator.setErrorHandler(new ErrorHandler() {
			public void warning(SAXParseException e) {
			}

			public void error(SAXParseException e) throws SAXException {
				Node node = (Node) validator.getProperty("http://apache.org/xml/properties/dom/current-element-node");
				List<String> path = new ArrayList<>();
				for (Node n = node; n instanceof Element; n = n.getParentNode())
					path.add(0, n.getLocalName());
				String msg = e.getMessage();
				found.add("instance.invalid " + id + " " + String.join("/", path) + " " + msg.substring(0, Math.max(0, msg.indexOf(':'))));
			}

			public void fatalError(SAXParseException e) throws SAXException {
				throw e;
			}
		});
		validator.validate(new DOMSource(doc));
	}

	// ConfigParser reads zk.xml namespace-free; zk.xsd is qualified with the zk config namespace.
	private static void toConfigNamespace(Document doc, Element el) {
		Element renamed = (Element) doc.renameNode(el, ZK_CONFIG_NS, el.getLocalName());
		for (Element child : children(renamed, null))
			toConfigNamespace(doc, child);
	}
}
