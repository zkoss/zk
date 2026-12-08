/* ZulXsdTest.java

		Purpose:
				
		Description:
				
		History:
				Wed Dec  9 10:47:46 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.schema;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.zkoss.zktest.zats.schema.SchemaChecks.assertMatchesBaseline;
import static org.zkoss.zktest.zats.schema.SchemaChecks.children;
import static org.zkoss.zktest.zats.schema.SchemaChecks.compile;
import static org.zkoss.zktest.zats.schema.SchemaChecks.globals;
import static org.zkoss.zktest.zats.schema.SchemaChecks.localPart;
import static org.zkoss.zktest.zats.schema.SchemaChecks.parse;
import static org.zkoss.zktest.zats.schema.SchemaChecks.stripComments;
import static org.zkoss.zktest.zats.schema.SchemaChecks.xsdPath;
import static org.zkoss.zktest.zats.schema.SchemaChecks.zkDir;

import java.beans.Introspector;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import javassist.ClassPool;
import javassist.CtMethod;
import javassist.LoaderClassPath;
import javassist.NotFoundException;
import javassist.bytecode.CodeIterator;
import javassist.bytecode.ConstPool;
import javassist.bytecode.MethodInfo;
import javassist.bytecode.Opcode;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import javassist.expr.MethodCall;
import javassist.expr.NewExpr;
import javassist.util.proxy.RuntimeSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import org.zkoss.bind.impl.AnnotateBinderHelper;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.DynamicPropertied;
import org.zkoss.zk.ui.ext.Includer;
import org.zkoss.zk.ui.metainfo.ComponentDefinition;
import org.zkoss.zk.ui.metainfo.LanguageDefinition;

@Tag("SchemaOnly")
public class ZulXsdTest {
	private static final String NS = "http://www.zkoss.org/2005/zul";
	private static final Set<String> CE_MODULES = Set.of("zcommon", "zel", "zweb", "zk", "zul", "zhtml", "zkbind", "zkplus");
	private static final Set<String> EE_MODULES = Set.of("zkex", "zkmax", "zuti", "za11y");
	private static final Pattern EE_CLASS = Pattern.compile("org\\.zkoss\\.(?:zkex|zkmax|zuti|za11y)\\..*");
	private static final Pattern EE_WIDGET = Pattern.compile("(?:zkex|zkmax|zuti|za11y)\\..*");
	private static final ClassLoader LOADER = ZulXsdTest.class.getClassLoader();
	private static Schema _schema;

	// By design, though no code says so; each value is the reason.
	private static final Map<String, String> NO_ATTRIBUTE = Map.of(
			"page", "Component#setPage attaches a root component to a page; ZUML attaches every component by its element position");
	private static final Map<String, String> NO_ELEMENT = Map.of(
			"macro", "base definition of macro components; a page declares its own with the component directive");
	private static final Map<String, String> OTHER_PRODUCT = Map.of(
			"calendars", "ZK Calendar, a separate product not on the zktest classpath",
			"charts", "ZK Charts, a separate product not on the zktest classpath",
			"pivottable", "ZK Pivottable, a separate product not on the zktest classpath");

	@Test
	public void zulXsdCompiles() throws Exception {
		List<String> errors = new ArrayList<>();
		compile("zul.xsd", errors);
		assertTrue(errors.isEmpty(), "schema errors:\n" + String.join("\n", errors));
	}

	@Test
	public void zulXsdMatchesComponents() throws Exception {
		Map<String, Set<String>> declared;
		try (InputStream in = LOADER.getResourceAsStream("metainfo/xml/zul.xsd")) {
			if (in == null)
				fail("metainfo/xml/zul.xsd is not on the test classpath");
			declared = elementAttributes(parse(in)); // the zul jar the component classes come from
		}
		LanguageDefinition langdef = LanguageDefinition.lookup("xul/html");
		List<ComponentDefinition> compdefs = new ArrayList<>(langdef.getComponentDefinitions());
		compdefs.addAll(langdef.getShadowDefinitions());
		Zuml zuml = new Zuml();
		Set<String> unusedExceptions = new TreeSet<>(NO_ATTRIBUTE.keySet());
		unusedExceptions.addAll(NO_ELEMENT.keySet());
		unusedExceptions.addAll(OTHER_PRODUCT.keySet());
		Set<String> found = new TreeSet<>();
		Set<String> components = new HashSet<>();
		for (ComponentDefinition compdef : compdefs) {
			String name = compdef.getName();
			components.add(name);
			if (!isZkModule(moduleOf(compdef.getDeclarationURL())))
				continue; // an add-on on the zktest classpath (gmapsz, ckez) follows its own release
			Set<String> xsdAttrs = declared.get(name);
			Class<?> cls = implementationClass(compdef);
			if (xsdAttrs == null) {
				if (cls != null && Modifier.isAbstract(cls.getModifiers()))
					continue; // a base definition others extend (layoutregion): ZUML cannot instantiate it as an element
				if (NO_ELEMENT.containsKey(name))
					unusedExceptions.remove(name);
				else
					found.add("zulxsd.missing-element " + name);
				continue;
			}
			if (cls == null)
				continue; // metainfoReferencesResolve reports the component-class
			Set<String> required = attributesOf(cls, false);
			Set<String> accepted = attributesOf(cls, true);
			Set<String> xsdKeys = new HashSet<>();
			for (String attr : xsdAttrs) {
				String key = setterKey(attr);
				xsdKeys.add(key);
				if (!accepted.contains(key) && !DynamicPropertied.class.isAssignableFrom(cls) && !zuml.attributes.contains(attr)
						&& !(isEvent(attr) && (firesInBytecode(cls, attr) || zuml.engineEvents.contains(attr))))
					found.add("zulxsd.stale-attribute " + name + "." + attr);
			}
			Set<String> internal = internalSetters(cls);
			Set<String> revoked = revokedSetters(cls);
			for (String key : required) {
				String attr = attributeName(key);
				if (xsdKeys.contains(key) || internal.contains(key) || zuml.assigned.contains(key) || isAlias(key, accepted, xsdKeys)
						|| revoked.contains(key) || (isEvent(attr) && revoked.contains(key.substring(2)))
						|| (isEvent(attr) && clientEvents(cls).contains(attr) && absorbed(cls, attr))
						|| ("Mold".equals(key) && compdef.getMoldNames().isEmpty())) // setMold throws "Unknown mold" for every value
					continue;
				if (NO_ATTRIBUTE.containsKey(attr))
					unusedExceptions.remove(attr);
				else
					found.add("zulxsd.missing-attribute " + name + "." + attr);
			}
		}
		for (String name : declared.keySet())
			if (!components.contains(name) && !zuml.elements.contains(name)) {
				if (OTHER_PRODUCT.containsKey(name))
					unusedExceptions.remove(name);
				else
					found.add("zulxsd.stale-element " + name);
			}
		assertMatchesBaseline("zulxsd.", found, key -> true);
		assertTrue(unusedExceptions.isEmpty(), "named exceptions that match nothing; delete them from ZulXsdTest: " + unusedExceptions);
	}

	@Test
	public void metainfoReferencesResolve() throws Exception {
		References refs = new References();
		refs.check();
		assertMatchesBaseline("reference.", refs.found, key -> {
			int space = key.indexOf(' '), colon = key.indexOf(':', space + 1);
			return colon > space && refs.modules.contains(key.substring(space + 1, colon));
		});
	}

	// The cases below read the source zul.xsd, compiled strictly: the file a change edits.
	private static synchronized Schema schema() throws SAXException {
		if (_schema == null)
			_schema = compile("zul.xsd", null);
		return _schema;
	}

	private static void validate(String zulContent) throws Exception {
		schema().newValidator().validate(new StreamSource(new StringReader(zulContent)));
	}

	private static String zul(String body) {
		return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
				+ "<zk xmlns=\"" + NS + "\">\n"
				+ body + "\n"
				+ "</zk>\n";
	}

	private static Map<String, Set<String>> elementAttributes(Document xsd) {
		Map<String, Element> types = globals(xsd, "complexType");
		Map<String, Element> groups = globals(xsd, "attributeGroup");
		Map<String, Set<String>> result = new TreeMap<>();
		for (Map.Entry<String, Element> global : globals(xsd, "element").entrySet()) {
			Element el = global.getValue();
			Set<String> attrs = new TreeSet<>();
			if (el.hasAttribute("type")) {
				Element type = types.get(localPart(el.getAttribute("type")));
				if (type != null)
					collectAttributes(type, types, groups, attrs);
			} else {
				for (Element type : children(el, "complexType"))
					collectAttributes(type, types, groups, attrs);
			}
			result.put(global.getKey(), attrs);
		}
		return result;
	}

	private static void collectAttributes(Element node, Map<String, Element> types, Map<String, Element> groups, Set<String> attrs) {
		for (Element child : children(node, null)) {
			switch (child.getLocalName()) {
			case "attribute":
				attrs.add(child.getAttribute("name"));
				break;
			case "attributeGroup":
				collectAttributes(groups.get(localPart(child.getAttribute("ref"))), types, groups, attrs);
				break;
			case "complexContent":
			case "simpleContent":
				collectAttributes(child, types, groups, attrs);
				break;
			case "extension":
			case "restriction":
				Element base = types.get(localPart(child.getAttribute("base")));
				if (base != null)
					collectAttributes(base, types, groups, attrs);
				collectAttributes(child, types, groups, attrs);
				break;
			default:
				break; // content models: element declarations, not attributes
			}
		}
	}

	private static Class<?> implementationClass(ComponentDefinition compdef) {
		Object impl = compdef.getImplementationClass();
		String name = impl instanceof Class ? ((Class<?>) impl).getName() : (String) impl;
		try {
			return Class.forName(name, true, LOADER); // initialized, so its static addClientEvent calls have run
		} catch (Throwable ex) {
			return null;
		}
	}

	private static Set<String> attributesOf(Class<?> cls, boolean withDeprecated) throws Exception {
		Set<String> keys = new HashSet<>();
		for (Method m : cls.getMethods())
			if (m.getName().length() > 3 && m.getName().startsWith("set") && m.getParameterCount() == 1
					&& !Modifier.isStatic(m.getModifiers()) && !m.isBridge() && !m.isSynthetic()
					&& (withDeprecated || !m.isAnnotationPresent(Deprecated.class)))
				keys.add(m.getName().substring(3));
		for (String evt : clientEvents(cls))
			keys.add(setterKey(evt));
		return keys;
	}

	@SuppressWarnings("unchecked")
	private static Collection<String> clientEvents(Class<?> cls) throws Exception {
		Field field = AbstractComponent.class.getDeclaredField("_clientEvents");
		field.setAccessible(true);
		Map<Class<?>, Map<String, Integer>> all = (Map<Class<?>, Map<String, Integer>>) field.get(null);
		for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
			Map<String, Integer> events = all.get(c);
			if (events != null)
				return events.keySet();
		}
		return Collections.emptySet();
	}

	private static final Map<Class<?>, byte[]> BYTECODE = new HashMap<>();

	// A server-posted event: its name is a string constant of the class, a superclass or a member class.
	private static boolean firesInBytecode(Class<?> cls, String event) throws IOException {
		byte[] ascii = event.getBytes(StandardCharsets.US_ASCII);
		byte[] utf8 = new byte[ascii.length + 3];
		utf8[0] = 1; // CONSTANT_Utf8
		utf8[1] = (byte) (ascii.length >> 8);
		utf8[2] = (byte) ascii.length;
		System.arraycopy(ascii, 0, utf8, 3, ascii.length);
		for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass())
			if (containsConstant(c, utf8))
				return true;
		return false;
	}

	private static boolean containsConstant(Class<?> cls, byte[] utf8) throws IOException {
		byte[] code = BYTECODE.get(cls);
		if (code == null) {
			try (InputStream in = cls.getClassLoader().getResourceAsStream(cls.getName().replace('.', '/') + ".class")) {
				code = in != null ? in.readAllBytes() : new byte[0];
			}
			BYTECODE.put(cls, code);
		}
		outer: for (int i = 0; i + utf8.length <= code.length; i++) {
			for (int j = 0; j < utf8.length; j++)
				if (code[i + j] != utf8[j])
					continue outer;
			return true;
		}
		Class<?>[] members;
		try {
			members = cls.getDeclaredClasses();
		} catch (LinkageError ex) {
			return false; // an add-on member class referring to a class this ZK no longer has
		}
		for (Class<?> member : members)
			if (containsConstant(member, utf8))
				return true;
		return false;
	}

	private static boolean isEvent(String attr) {
		return attr.length() > 2 && attr.startsWith("on") && Character.isUpperCase(attr.charAt(2));
	}

	// Two setters of one attribute, equal ignoring case (setZIndex, setZindex): required under the lower-case-led name.
	private static boolean isAlias(String key, Set<String> setters, Set<String> xsdKeys) {
		for (String twin : setters)
			if (!twin.equals(key) && twin.equalsIgnoreCase(key)
					&& (xsdKeys.contains(twin) || Character.isUpperCase(attributeName(key).charAt(0))))
				return true;
		return false;
	}

	// Setters only ZK calls: declared only by a *.sys interface ("Application developers shall never use them",
	// zk/ui/sys/package.html), or Includer callbacks ("Used only for implementing an includer component").
	private static Set<String> internalSetters(Class<?> cls) {
		Set<String> internal = new HashSet<>(), api = new HashSet<>();
		Set<Class<?>> types = new HashSet<>();
		for (Class<?> c = cls; c != null; c = c.getSuperclass())
			collectInterfaces(c, types);
		for (Class<?> type : types)
			for (Method m : type.getDeclaredMethods())
				if (m.getName().length() > 3 && m.getName().startsWith("set") && m.getParameterCount() == 1)
					(type.getPackageName().endsWith(".sys") || type == Includer.class ? internal : api).add(m.getName().substring(3));
		internal.removeAll(api);
		return internal;
	}

	private static final ClassPool POOL = new ClassPool(true);
	static {
		POOL.appendClassPath(new LoaderClassPath(LOADER));
	}

	// A setter that overrides a public superclass setter only to throw UnsupportedOperationException, never calling super
	// (Center#setOpen, Combobox#setRows): the subclass revokes the attribute it inherits.
	private static Set<String> revokedSetters(Class<?> cls) throws Exception {
		Set<String> keys = new HashSet<>();
		for (Method m : cls.getMethods()) {
			Class<?> sup = m.getDeclaringClass().getSuperclass();
			if (m.getName().length() <= 3 || !m.getName().startsWith("set") || m.getParameterCount() != 1 || sup == null)
				continue;
			try {
				sup.getMethod(m.getName(), m.getParameterTypes());
			} catch (NoSuchMethodException ex) {
				continue;
			}
			if (onlyThrowsUnsupported(m))
				keys.add(m.getName().substring(3));
		}
		return keys;
	}

	private static boolean onlyThrowsUnsupported(Method m) throws Exception {
		CtMethod method = POOL.get(m.getDeclaringClass().getName()).getMethod(m.getName(), RuntimeSupport.makeDescriptor(m));
		boolean[] throwsUnsupported = {false}, doesMore = {false};
		method.instrument(new ExprEditor() {
			public void edit(NewExpr e) {
				if (UnsupportedOperationException.class.getName().equals(e.getClassName()))
					throwsUnsupported[0] = true;
				else if (!StringBuilder.class.getName().equals(e.getClassName()))
					doesMore[0] = true;
			}

			public void edit(MethodCall e) {
				if (e.isSuper() || !StringBuilder.class.getName().equals(e.getClassName()))
					doesMore[0] = true;
			}

			public void edit(FieldAccess e) {
				if (e.isWriter())
					doesMore[0] = true;
			}
		});
		return throwsUnsupported[0] && !doesMore[0];
	}

	private static final String SERVICE_DESC = "(Lorg/zkoss/zk/au/AuRequest;Z)V";
	private static final Set<String> POSTS = Set.of("postEvent", "sendEvent", "echoEvent");

	// A client event no listener hears: each service branch of the nearest class matching it posts no event of that name
	// and never reaches super.service (Grid onScrollPos). Bytecode, as Events/ZulEvents/component constants arrive inlined.
	private static boolean absorbed(Class<?> cls, String event) throws Exception {
		for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass())
			for (MethodInfo m : POOL.get(c.getName()).getClassFile2().getMethods())
				if ("service".equals(m.getName()) && SERVICE_DESC.equals(m.getDescriptor())) {
					Boolean result = absorbedIn(cls, m, event);
					if (result != null)
						return result;
				}
		return false;
	}

	// null when no branch compares the command with event
	private static Boolean absorbedIn(Class<?> cls, MethodInfo service, String event) throws Exception {
		ConstPool cp = service.getConstPool();
		CodeIterator it = service.getCodeAttribute().iterator();
		List<Integer> pcs = new ArrayList<>();
		while (it.hasNext())
			pcs.add(it.next());
		boolean matched = false, stringSwitch = false;
		for (int i = 0; i < pcs.size(); i++) {
			String[] call = methodRef(it, cp, pcs.get(i));
			int next = i + 1 < pcs.size() ? it.byteAt(pcs.get(i + 1)) : -1;
			stringSwitch |= call != null && "hashCode".equals(call[1]) && "java.lang.String".equals(call[0])
					&& (next == Opcode.LOOKUPSWITCH || next == Opcode.TABLESWITCH);
			if (!event.equals(stringOperand(it, cp, pcs.get(i))))
				continue;
			int eq = -1;
			for (int j = i + 1; j <= i + 3 && j + 1 < pcs.size() && eq < 0; j++) {
				String[] ref = methodRef(it, cp, pcs.get(j));
				if (ref != null && "java.lang.String".equals(ref[0]) && "equals".equals(ref[1]))
					eq = j;
			}
			if (eq < 0)
				continue; // not a comparison with the command
			if (stringSwitch || it.byteAt(pcs.get(eq + 1)) != Opcode.IFEQ)
				return false; // a string switch (Pdfviewer) or a || condition: the branch body cannot be told
			matched = true;
			int cmd = eq == i + 1 && i > 0 ? localLoaded(it, pcs.get(i - 1)) : eq == i + 2 ? localLoaded(it, pcs.get(i + 1)) : -1;
			int from = eq + 2, end = pcs.get(eq + 1) + it.s16bitAt(pcs.get(eq + 1) + 1), to = from;
			while (to < pcs.size() && pcs.get(to) < end)
				to++;
			List<Integer> reached = new ArrayList<>(pcs.subList(from, to));
			int last = to > from ? it.byteAt(pcs.get(to - 1)) : -1;
			if (last != Opcode.ATHROW && (last < Opcode.IRETURN || last > Opcode.RETURN))
				continuation(it, pcs, last == Opcode.GOTO ? pcs.get(to - 1) + it.s16bitAt(pcs.get(to - 1) + 1) : end, reached);
			boolean posts = false, names = false;
			for (int pc : reached) {
				names |= event.equals(stringOperand(it, cp, pc)) || (cmd >= 0 && localLoaded(it, pc) == cmd);
				String[] ref = methodRef(it, cp, pc);
				if (ref == null)
					continue;
				if (it.byteAt(pc) == Opcode.INVOKESPECIAL && "service".equals(ref[1]) && SERVICE_DESC.equals(ref[2]))
					return false;
				if (POSTS.contains(ref[1])) {
					posts = true;
				} else if ("getCommand".equals(ref[1]) || isEventFactory(ref[2])) {
					names = true;
				} else if (postsIn(cls, ref, 2)) {
					posts = names = true; // a post in a helper method: its name cannot be told
				}
			}
			if (posts && names)
				return false;
		}
		return matched ? Boolean.TRUE : null;
	}

	// What runs after a branch up to the method's end: `if (cmd.equals(E)) {…} super.service(…)` (Timer) reaches super.
	private static void continuation(CodeIterator it, List<Integer> pcs, int pc, List<Integer> reached) {
		Set<Integer> seen = new HashSet<>();
		for (int k = pcs.indexOf(pc); k >= 0 && k < pcs.size() && seen.add(pcs.get(k)); k++) {
			int op = it.byteAt(pcs.get(k));
			reached.add(pcs.get(k));
			if (op == Opcode.ATHROW || op >= Opcode.IRETURN && op <= Opcode.RETURN)
				return;
			if (op == Opcode.GOTO)
				k = pcs.indexOf(pcs.get(k) + it.s16bitAt(pcs.get(k) + 1)) - 1;
		}
	}

	// An own or inherited method of cls whose body, or a callee of the same kind, posts an event
	private static boolean postsIn(Class<?> cls, String[] ref, int depth) throws Exception {
		if (depth == 0 || ref[1].startsWith("<"))
			return false;
		try {
			if (!Class.forName(ref[0], false, LOADER).isAssignableFrom(cls))
				return false;
			MethodInfo m = POOL.get(ref[0]).getMethod(ref[1], ref[2]).getMethodInfo2();
			if (m.getCodeAttribute() == null)
				return false;
			CodeIterator it = m.getCodeAttribute().iterator();
			while (it.hasNext()) {
				String[] callee = methodRef(it, m.getConstPool(), it.next());
				if (callee != null && (POSTS.contains(callee[1]) || postsIn(cls, callee, depth - 1)))
					return true;
			}
		} catch (ClassNotFoundException | NotFoundException ex) {
			return false;
		}
		return false;
	}

	private static boolean isEventFactory(String desc) {
		int close = desc.indexOf(')');
		if (!desc.substring(0, close).contains("Lorg/zkoss/zk/au/AuRequest;") || desc.charAt(close + 1) != 'L')
			return false;
		try {
			return Event.class.isAssignableFrom(Class.forName(desc.substring(close + 2, desc.length() - 1).replace('/', '.'), false, LOADER));
		} catch (ClassNotFoundException ex) {
			return false;
		}
	}

	// The string an ldc pushes, or a static String field holds (Biglistbox's non-final ON_ADJUST_ROWS)
	private static String stringOperand(CodeIterator it, ConstPool cp, int pc) {
		int op = it.byteAt(pc);
		if (op == Opcode.GETSTATIC) {
			int index = it.u16bitAt(pc + 1);
			if (!"Ljava/lang/String;".equals(cp.getFieldrefType(index)))
				return null;
			try {
				for (Class<?> c = Class.forName(cp.getFieldrefClassName(index), true, LOADER); c != null; c = c.getSuperclass())
					for (Field f : c.getDeclaredFields())
						if (f.getName().equals(cp.getFieldrefName(index)) && Modifier.isStatic(f.getModifiers())) {
							f.setAccessible(true);
							return (String) f.get(null);
						}
			} catch (ReflectiveOperationException | LinkageError ex) {
				return null;
			}
			return null;
		}
		int index = op == Opcode.LDC ? it.byteAt(pc + 1) : op == Opcode.LDC_W ? it.u16bitAt(pc + 1) : 0;
		return index > 0 && cp.getTag(index) == ConstPool.CONST_String ? cp.getStringInfo(index) : null;
	}

	private static int localLoaded(CodeIterator it, int pc) {
		int op = it.byteAt(pc);
		return op == Opcode.ALOAD ? it.byteAt(pc + 1) : op >= Opcode.ALOAD_0 && op <= Opcode.ALOAD_3 ? op - Opcode.ALOAD_0 : -1;
	}

	// {class, name, descriptor} of an invoke instruction, null for any other
	private static String[] methodRef(CodeIterator it, ConstPool cp, int pc) {
		int op = it.byteAt(pc);
		if (op != Opcode.INVOKEVIRTUAL && op != Opcode.INVOKESPECIAL && op != Opcode.INVOKESTATIC && op != Opcode.INVOKEINTERFACE)
			return null;
		int index = it.u16bitAt(pc + 1);
		return cp.getTag(index) == ConstPool.CONST_InterfaceMethodref
				? new String[] {cp.getInterfaceMethodrefClassName(index), cp.getInterfaceMethodrefName(index), cp.getInterfaceMethodrefType(index)}
				: new String[] {cp.getMethodrefClassName(index), cp.getMethodrefName(index), cp.getMethodrefType(index)};
	}

	private static void collectInterfaces(Class<?> cls, Set<Class<?>> result) {
		for (Class<?> i : cls.getInterfaces())
			if (result.add(i))
				collectInterfaces(i, result);
	}

	// What ZUML consumes itself, taken from the code that consumes it, so the xsd may declare it with no setter behind it.
	private static final class Zuml {
		private static final Pattern PARSER_ATTRIBUTE = Pattern.compile("\"(\\w+)\"\\.equals\\(attnm\\)\\s*(?:&&|\\|\\|)\\s*!?isZkAttr\\(");
		private static final Pattern ANNOTATION_SELF = Pattern.compile("\"(\\w+)\"\\.equals\\(nm\\)\\s*\\?\\s*null");
		private static final Pattern PARSER_ELEMENT = Pattern.compile("\"([\\w-]+)\"\\.equals\\(nm\\)\\s*&&\\s*isZkElement\\(");
		private static final Pattern EVENT_CONSTANT = Pattern.compile("\\bEvents\\.(ON_\\w+)");
		private static final Pattern CLIENT_ATTRIBUTE_SETTER = Pattern.compile(
				"CLIENT_NAMESPACE\\.equals\\(uri\\)[^{]*\\{[^{}]*?\"\\w+\"\\.equals\\(name\\)\\)\\s*\\{[^{}]*?compInfo\\.set(\\w+)\\(");

		final Set<String> attributes = new HashSet<>();
		final Set<String> elements = new HashSet<>();
		final Set<String> engineEvents = new HashSet<>();
		final Set<String> assigned = new HashSet<>();

		Zuml() throws Exception {
			Path ui = zkDir().resolve("zk/src/main/java/org/zkoss/zk/ui");
			String parser = stripComments(Files.readString(ui.resolve("metainfo/Parser.java")));
			collect(PARSER_ATTRIBUTE, parser, attributes);
			collect(ANNOTATION_SELF, parser, attributes); // self="@..." annotates the component itself
			collect(PARSER_ELEMENT, parser, elements);
			collect(CLIENT_ATTRIBUTE_SETTER, parser, assigned); // w:use sets the widget class
			for (Field field : AnnotateBinderHelper.class.getFields()) // the binder reads these as annotations, never as properties
				if (field.getName().endsWith("_ATTR") && field.getType() == String.class && Modifier.isStatic(field.getModifiers()))
					attributes.add((String) field.get(null));
			Set<String> constants = new HashSet<>();
			for (String engine : List.of("impl/UiEngineImpl.java", "impl/DesktopImpl.java")) // the engine posts these to components
				collect(EVENT_CONSTANT, stripComments(Files.readString(ui.resolve(engine))), constants);
			for (String constant : constants)
				engineEvents.add((String) Events.class.getField(constant).get(null));
			if (attributes.isEmpty() || elements.isEmpty() || engineEvents.isEmpty() || assigned.isEmpty())
				throw new IllegalStateException("found no ZUML attribute, element, engine event or w:use setter: has Parser, UiEngineImpl or DesktopImpl changed shape?");
		}

		private static void collect(Pattern pattern, String src, Set<String> result) {
			Matcher m = pattern.matcher(src);
			while (m.find())
				result.add(m.group(1));
		}
	}

	// ZUML sets attribute foo through setFoo, so names compare as setter suffixes.
	private static String setterKey(String attr) {
		return Character.toUpperCase(attr.charAt(0)) + attr.substring(1);
	}

	private static String attributeName(String key) {
		return key.startsWith("On") && key.length() > 2 && Character.isUpperCase(key.charAt(2))
				? "on" + key.substring(2) : Introspector.decapitalize(key);
	}

	private static boolean isZkModule(String module) {
		return CE_MODULES.contains(module) || EE_MODULES.contains(module);
	}

	private static String moduleOf(URL url) {
		if (url == null)
			return "";
		String s = url.toString();
		Matcher jar = Pattern.compile("/([^/!]+?)-\\d[^/!]*\\.jar!/").matcher(s);
		if (jar.find())
			return jar.group(1);
		if (s.startsWith("jar:"))
			return ""; // a jar named without -<version> (-Piceblue_cJar=../dist/lib/iceblue_c.jar) is not a ZK module
		Path p = Paths.get(URI.create(s.substring(0, s.indexOf("/metainfo/") + 1)));
		if (p.endsWith(Paths.get("build", "resources", "main")))
			return p.getParent().getParent().getParent().getFileName().toString();
		if (p.endsWith(Paths.get("bin", "main")))
			return p.getParent().getParent().getFileName().toString();
		return p.getFileName().toString();
	}

	private static final class References {
		private static final List<String> METAINFO = List.of("metainfo/zk/lang.xml", "metainfo/zk/lang-addon.xml", "metainfo/zk/config.xml");
		final Set<String> found = new TreeSet<>();
		final Set<String> modules = new TreeSet<>();
		private final Map<String, Path> _wpds = new TreeMap<>(); // module:path -> file
		private final Set<String> _packages = new HashSet<>();
		private final Set<String> _widgets = new HashSet<>();
		private final List<FileSystem> _jars = new ArrayList<>();

		void check() throws Exception {
			Map<String, URL> metainfo = new TreeMap<>();
			for (String res : METAINFO)
				for (URL url : Collections.list(LOADER.getResources(res))) {
					String module = moduleOf(url);
					if (isZkModule(module)) {
						metainfo.put(module + ":" + res, url);
						if (modules.add(module))
							collectWpds(module, url, res);
					}
				}
			try {
				Map<String, Element> wpds = new TreeMap<>();
				for (Map.Entry<String, Path> wpd : _wpds.entrySet())
					try (InputStream in = Files.newInputStream(wpd.getValue())) {
						wpds.put(wpd.getKey(), parse(in).getDocumentElement());
					}
				for (Element pkg : wpds.values())
					registerWpd(pkg);
				for (Map.Entry<String, Element> wpd : wpds.entrySet())
					checkWpd(wpd.getKey(), wpd.getValue());
				for (Map.Entry<String, URL> res : metainfo.entrySet())
					try (InputStream in = res.getValue().openStream()) {
						checkMetainfo(res.getKey(), parse(in));
					}
			} finally {
				for (FileSystem fs : _jars)
					fs.close();
			}
		}

		private void collectWpds(String module, URL url, String res) throws IOException {
			String s = url.toString();
			Path root;
			if (s.startsWith("jar:")) {
				FileSystem fs = FileSystems.newFileSystem(URI.create(s.substring(0, s.indexOf("!/") + 2)), Map.of());
				_jars.add(fs);
				root = fs.getPath("/");
			} else {
				root = Paths.get(URI.create(s.substring(0, s.length() - res.length())));
			}
			Path js = root.resolve("web/js");
			if (!Files.isDirectory(js))
				return;
			try (Stream<Path> files = Files.walk(js)) {
				for (Path wpd : files.filter(f -> "zk.wpd".equals(f.getFileName() + "")).collect(Collectors.toList()))
					_wpds.put(module + ":" + root.relativize(wpd).toString().replace('\\', '/'), wpd);
			}
		}

		private void registerWpd(Element pkg) {
			String name = pkg.getAttribute("name");
			_packages.add(name);
			for (Element widget : children(pkg, "widget"))
				_widgets.add(name + "." + widget.getAttribute("name"));
		}

		private void checkWpd(String id, Element pkg) {
			String dir = id.substring(id.indexOf(':') + 1, id.lastIndexOf('/') + 1);
			for (String dep : pkg.getAttribute("depends").split(","))
				if (!dep.trim().isEmpty() && !_packages.contains(dep.trim()))
					found.add("reference.package " + id + " " + dep.trim());
			for (Element script : children(pkg, "script")) {
				String src = script.getAttribute("src");
				if (!src.isEmpty() && !src.contains("*"))
					resource(id, src.startsWith("~./") ? "web/" + src.substring(3) : src.startsWith("/") ? "web" + src : dir + src);
			}
			for (Element widget : children(pkg, "widget"))
				if (!"true".equals(widget.getAttribute("moldOnly")))
					resource(id, dir + widget.getAttribute("name") + ".js");
		}

		private void checkMetainfo(String id, Document doc) {
			String module = id.substring(0, id.indexOf(':'));
			boolean ce = CE_MODULES.contains(module);
			Element root = doc.getDocumentElement();
			String language = children(root, "language-name").stream().map(e -> e.getTextContent().trim()).findFirst().orElse(null);
			walk(id, ce, root);
			for (Element prop : children(root, "library-property")) {
				String name = text(prop, "name");
				if (name == null || !name.endsWith(".class"))
					continue;
				List<Element> values = new ArrayList<>(children(prop, "value"));
				for (Element list : children(prop, "list"))
					values.addAll(children(list, "value"));
				for (Element value : values)
					className(id, ce, value.getTextContent().trim());
			}
			for (Element comp : children(root, "component")) {
				String compWidget = text(comp, "widget-class");
				for (Element mold : children(comp, "mold")) {
					String widget = text(mold, "widget-class");
					if (widget == null)
						widget = compWidget;
					if (widget == null && language != null)
						widget = inheritedWidget(language, text(comp, "component-name"));
					for (String elnm : List.of("mold-uri", "css-uri")) {
						String uri = text(mold, elnm);
						if (uri == null || uri.startsWith("~") || uri.contains("${"))
							continue; // ~./ URIs: walk
						if (uri.startsWith("/"))
							resource(id, "web" + uri);
						else if (widget == null || widget.contains("${"))
							found.add("reference.resource " + id + " " + uri);
						else
							resource(id, "web/js/" + widget.substring(0, widget.lastIndexOf('.')).replace('.', '/') + "/" + uri);
					}
				}
			}
		}

		private static String inheritedWidget(String language, String name) {
			try {
				ComponentDefinition compdef = LanguageDefinition.lookup(language).getComponentDefinitionIfAny(name);
				return compdef != null ? compdef.getDefaultWidgetClass(null) : null;
			} catch (Exception ex) {
				return null;
			}
		}

		private void walk(String id, boolean ce, Element el) {
			String elnm = el.getLocalName() != null ? el.getLocalName() : el.getTagName();
			String text = children(el, null).isEmpty() ? el.getTextContent().trim() : null;
			if (text != null && !text.isEmpty() && !text.contains("${")) {
				if ("widget-class".equals(elnm))
					widget(id, ce, text);
				else if (elnm.endsWith("-class"))
					className(id, ce, text);
				else if ("widget-package".equals(elnm))
					wpdPackage(id, text);
				else if (text.startsWith("~./"))
					resource(id, "web/" + text.substring(3));
			}
			NamedNodeMap attrs = el.getAttributes();
			for (int i = 0; i < attrs.getLength(); i++) {
				String value = attrs.item(i).getNodeValue().trim();
				if ("javascript".equals(elnm) && "package".equals(attrs.item(i).getNodeName()))
					wpdPackage(id, value);
				else if (value.startsWith("~./") && !value.contains("${") && !value.contains("*"))
					resource(id, "web/" + value.substring(3));
			}
			for (Element child : children(el, null))
				walk(id, ce, child);
		}

		private void className(String id, boolean ce, String name) {
			if (ce && EE_CLASS.matcher(name).matches())
				found.add("reference.ee-class " + id + " " + name);
			try {
				Class.forName(name, false, LOADER);
			} catch (Throwable ex) {
				found.add("reference.class " + id + " " + name);
			}
		}

		private void widget(String id, boolean ce, String name) {
			if (ce && EE_WIDGET.matcher(name).matches())
				found.add("reference.ee-widget " + id + " " + name);
			if (!_widgets.contains(name))
				found.add("reference.widget " + id + " " + name);
		}

		private void wpdPackage(String id, String name) {
			if (!_packages.contains(name))
				found.add("reference.package " + id + " " + name);
		}

		private void resource(String id, String path) {
			String normalized = Paths.get(path).normalize().toString().replace('\\', '/');
			if (LOADER.getResource(normalized) == null)
				found.add("reference.resource " + id + " " + normalized);
		}

		private static String text(Element parent, String localName) {
			List<Element> els = children(parent, localName);
			return els.isEmpty() ? null : els.get(0).getTextContent().trim();
		}
	}

	@Nested
	class ContainerChildren {
		// anyGroup containers — should accept MULTIPLE children

		@Nested
		class ToolbarTests {
			@Test
			public void toolbarWithMultipleToolbarbuttons() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <toolbarbutton label=\"A\"/>\n"
						+ "  <toolbarbutton label=\"B\"/>\n"
						+ "  <toolbarbutton label=\"C\"/>\n"
						+ "</toolbar>"
				)), "toolbar should allow multiple toolbarbutton children");
			}

			@Test
			public void toolbarWithMixedChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <toolbarbutton label=\"Save\"/>\n"
						+ "  <separator/>\n"
						+ "  <toolbarbutton label=\"Cancel\"/>\n"
						+ "  <space/>\n"
						+ "  <label value=\"Status\"/>\n"
						+ "</toolbar>"
				)), "toolbar should allow mixed child types");
			}

			@Test
			public void toolbarEmpty() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar/>"
				)), "toolbar should allow zero children");
			}

			@Test
			public void toolbarWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <toolbarbutton label=\"Only\"/>\n"
						+ "</toolbar>"
				)), "toolbar should allow single child");
			}

			@Test
			public void toolbarWithBaseGroupChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <custom-attributes myAttr=\"val\"/>\n"
						+ "  <toolbarbutton label=\"A\"/>\n"
						+ "  <toolbarbutton label=\"B\"/>\n"
						+ "</toolbar>"
				)), "toolbar should allow baseGroup + component children");
			}
		}

		// Other anyGroup containers — should accept MULTIPLE children

		@Nested
		class AnyGroupContainerTests {
			@Test
			public void divWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<div>\n"
						+ "  <label value=\"A\"/>\n"
						+ "  <label value=\"B\"/>\n"
						+ "  <button label=\"C\"/>\n"
						+ "</div>"
				)), "div should allow multiple children");
			}

			@Test
			public void windowWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<window>\n"
						+ "  <label value=\"Title\"/>\n"
						+ "  <textbox/>\n"
						+ "  <button label=\"OK\"/>\n"
						+ "</window>"
				)), "window should allow multiple children");
			}

			@Test
			public void hlayoutWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<hlayout>\n"
						+ "  <button label=\"A\"/>\n"
						+ "  <button label=\"B\"/>\n"
						+ "  <button label=\"C\"/>\n"
						+ "</hlayout>"
				)), "hlayout should allow multiple children");
			}

			@Test
			public void vlayoutWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<vlayout>\n"
						+ "  <label value=\"Row1\"/>\n"
						+ "  <label value=\"Row2\"/>\n"
						+ "</vlayout>"
				)), "vlayout should allow multiple children");
			}

			@Test
			public void groupboxWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<groupbox>\n"
						+ "  <caption label=\"Info\"/>\n"
						+ "  <label value=\"A\"/>\n"
						+ "  <label value=\"B\"/>\n"
						+ "</groupbox>"
				)), "groupbox should allow multiple children");
			}

			@Test
			public void spanWithMultipleChildren() {
				assertDoesNotThrow(() -> validate(zul(
						"<span>\n"
						+ "  <label value=\"A\"/>\n"
						+ "  <label value=\"B\"/>\n"
						+ "</span>"
				)), "span should allow multiple children");
			}
		}

		// anyGroupSingle containers — should accept AT MOST ONE main component

		@Nested
		class AnyGroupSingleTests {

			// borderlayout center (centerType)

			@Test
			public void centerWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <div>content</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "center should allow one main child");
			}

			@Test
			public void centerWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <div>first</div>\n"
						+ "    <div>second</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "center should reject two main children (anyGroupSingle maxOccurs=1)");
			}

			@Test
			public void centerEmpty() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center/>\n"
						+ "</borderlayout>"
				)), "center should allow zero children");
			}

			@Test
			public void centerWithCaptionAndOneChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <caption label=\"Title\"/>\n"
						+ "    <div>content</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "center should allow caption + one main child");
			}

			@Test
			public void centerWithBaseGroupAndOneChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <custom-attributes myAttr=\"val\"/>\n"
						+ "    <div>content</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "center should allow baseGroup + one main child");
			}

			@Test
			public void centerWithMultipleBaseGroupAndOneChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <custom-attributes a=\"1\"/>\n"
						+ "    <custom-attributes b=\"2\"/>\n"
						+ "    <div>content</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "center should allow multiple baseGroup + one main child");
			}

			// borderlayout east/west/north/south (layoutRegionType)

			@Test
			public void eastWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <east>\n"
						+ "    <label value=\"sidebar\"/>\n"
						+ "  </east>\n"
						+ "</borderlayout>"
				)), "east should allow one main child");
			}

			@Test
			public void eastWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<borderlayout>\n"
						+ "  <east>\n"
						+ "    <label value=\"A\"/>\n"
						+ "    <label value=\"B\"/>\n"
						+ "  </east>\n"
						+ "</borderlayout>"
				)), "east should reject two main children (layoutRegionType anyGroupSingle maxOccurs=1)");
			}

			@Test
			public void westWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <west>\n"
						+ "    <tree/>\n"
						+ "  </west>\n"
						+ "</borderlayout>"
				)), "west should allow one main child");
			}

			@Test
			public void westWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<borderlayout>\n"
						+ "  <west>\n"
						+ "    <tree/>\n"
						+ "    <listbox/>\n"
						+ "  </west>\n"
						+ "</borderlayout>"
				)), "west should reject two main children");
			}

			@Test
			public void northWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <north>\n"
						+ "    <toolbar>\n"
						+ "      <toolbarbutton label=\"X\"/>\n"
						+ "    </toolbar>\n"
						+ "  </north>\n"
						+ "</borderlayout>"
				)), "north should allow one main child");
			}

			@Test
			public void northWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<borderlayout>\n"
						+ "  <north>\n"
						+ "    <toolbar/>\n"
						+ "    <menubar/>\n"
						+ "  </north>\n"
						+ "</borderlayout>"
				)), "north should reject two main children");
			}

			@Test
			public void southWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <south>\n"
						+ "    <label value=\"footer\"/>\n"
						+ "  </south>\n"
						+ "</borderlayout>"
				)), "south should allow one main child");
			}

			@Test
			public void southWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<borderlayout>\n"
						+ "  <south>\n"
						+ "    <label value=\"A\"/>\n"
						+ "    <label value=\"B\"/>\n"
						+ "  </south>\n"
						+ "</borderlayout>"
				)), "south should reject two main children");
			}

			// panelchildren (panelchildrenType)

			@Test
			public void panelchildrenWithSingleChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<panel>\n"
						+ "  <panelchildren>\n"
						+ "    <div>content</div>\n"
						+ "  </panelchildren>\n"
						+ "</panel>"
				)), "panelchildren should allow one main child");
			}

			@Test
			public void panelchildrenWithTwoChildrenShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<panel>\n"
						+ "  <panelchildren>\n"
						+ "    <div>first</div>\n"
						+ "    <div>second</div>\n"
						+ "  </panelchildren>\n"
						+ "</panel>"
				)), "panelchildren should reject two main children (anyGroupSingle maxOccurs=1)");
			}

			@Test
			public void panelchildrenEmpty() {
				assertDoesNotThrow(() -> validate(zul(
						"<panel>\n"
						+ "  <panelchildren/>\n"
						+ "</panel>"
				)), "panelchildren should allow zero children");
			}

			@Test
			public void panelchildrenWithBaseGroupAndOneChild() {
				assertDoesNotThrow(() -> validate(zul(
						"<panel>\n"
						+ "  <panelchildren>\n"
						+ "    <custom-attributes foo=\"bar\"/>\n"
						+ "    <div>content</div>\n"
						+ "  </panelchildren>\n"
						+ "</panel>"
				)), "panelchildren should allow baseGroup + one main child");
			}
		}

		// baseGroup — structural/meta elements should be allowed everywhere

		@Nested
		class BaseGroupTests {
			@Test
			public void customAttributesInToolbar() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <custom-attributes a=\"1\"/>\n"
						+ "  <custom-attributes b=\"2\"/>\n"
						+ "</toolbar>"
				)), "baseGroup elements should be allowed in toolbar");
			}

			@Test
			public void templateInDiv() {
				assertDoesNotThrow(() -> validate(zul(
						"<div>\n"
						+ "  <template name=\"model\">\n"
						+ "    <label/>\n"
						+ "  </template>\n"
						+ "  <label value=\"content\"/>\n"
						+ "</div>"
				)), "baseGroup elements should be allowed in div");
			}

			@Test
			public void variablesInWindow() {
				assertDoesNotThrow(() -> validate(zul(
						"<window>\n"
						+ "  <variables myVar=\"hello\"/>\n"
						+ "  <label value=\"content\"/>\n"
						+ "</window>"
				)), "baseGroup elements should be allowed in window");
			}

			@Test
			public void multipleBaseGroupInCenter() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <center>\n"
						+ "    <custom-attributes a=\"1\"/>\n"
						+ "    <custom-attributes b=\"2\"/>\n"
						+ "    <custom-attributes c=\"3\"/>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "anyGroupSingle containers should still allow unlimited baseGroup");
			}
		}

		@Nested
		class EdgeCaseTests {

			@Test
			public void toolbarInsideBorderlayoutNorthWithMultipleButtons() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <north>\n"
						+ "    <toolbar>\n"
						+ "      <toolbarbutton label=\"New\"/>\n"
						+ "      <toolbarbutton label=\"Open\"/>\n"
						+ "      <toolbarbutton label=\"Save\"/>\n"
						+ "      <separator/>\n"
						+ "      <toolbarbutton label=\"Undo\"/>\n"
						+ "      <toolbarbutton label=\"Redo\"/>\n"
						+ "    </toolbar>\n"
						+ "  </north>\n"
						+ "  <center>\n"
						+ "    <div>Main content</div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "real-world: toolbar with many buttons inside borderlayout north");
			}

			@Test
			public void nestedToolbarsInDiv() {
				assertDoesNotThrow(() -> validate(zul(
						"<div>\n"
						+ "  <toolbar>\n"
						+ "    <toolbarbutton label=\"A\"/>\n"
						+ "    <toolbarbutton label=\"B\"/>\n"
						+ "  </toolbar>\n"
						+ "  <toolbar>\n"
						+ "    <toolbarbutton label=\"C\"/>\n"
						+ "    <toolbarbutton label=\"D\"/>\n"
						+ "  </toolbar>\n"
						+ "</div>"
				)), "multiple toolbars with multiple buttons inside div");
			}

			@Test
			public void fullBorderlayoutWithAllRegions() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <north>\n"
						+ "    <toolbar>\n"
						+ "      <toolbarbutton label=\"A\"/>\n"
						+ "      <toolbarbutton label=\"B\"/>\n"
						+ "    </toolbar>\n"
						+ "  </north>\n"
						+ "  <south>\n"
						+ "    <label value=\"footer\"/>\n"
						+ "  </south>\n"
						+ "  <east>\n"
						+ "    <tree/>\n"
						+ "  </east>\n"
						+ "  <west>\n"
						+ "    <listbox/>\n"
						+ "  </west>\n"
						+ "  <center>\n"
						+ "    <div>\n"
						+ "      <label value=\"A\"/>\n"
						+ "      <label value=\"B\"/>\n"
						+ "    </div>\n"
						+ "  </center>\n"
						+ "</borderlayout>"
				)), "complete borderlayout with all five regions");
			}

			@Test
			public void unknownElementShouldFail() {
				assertThrows(SAXException.class, () -> validate(zul(
						"<toolbar>\n"
						+ "  <nonExistentElement/>\n"
						+ "</toolbar>"
				)), "unknown element should be rejected by XSD");
			}

			@Test
			public void toolbarWithNestedComponents() {
				assertDoesNotThrow(() -> validate(zul(
						"<toolbar>\n"
						+ "  <combobutton label=\"Menu\">\n"
						+ "    <popup>\n"
						+ "      <label value=\"Item1\"/>\n"
						+ "      <label value=\"Item2\"/>\n"
						+ "    </popup>\n"
						+ "  </combobutton>\n"
						+ "  <toolbarbutton label=\"Action\"/>\n"
						+ "</toolbar>"
				)), "toolbar with combobutton+popup and toolbarbutton");
			}
		}
	}

	@Nested
	class RowsChildren {
		@Test
		public void rowsTypeAllowsGroupfootChild() throws Exception {
			// Per ZK-6080, groupfoot must be in the rowsType allowed-child list
			// alongside row and group.
			Document doc = parse(xsdPath("zul.xsd"));

			XPath xpath = XPathFactory.newInstance().newXPath();
			xpath.setNamespaceContext(new javax.xml.namespace.NamespaceContext() {
				public String getNamespaceURI(String prefix) {
					return "xs".equals(prefix) ? "http://www.w3.org/2001/XMLSchema" : null;
				}
				public String getPrefix(String uri) { return null; }
				public java.util.Iterator<String> getPrefixes(String uri) { return null; }
			});
			NodeList refs = (NodeList) xpath.evaluate(
					"//xs:complexType[@name='rowsType']/xs:choice/xs:element/@ref",
					doc, XPathConstants.NODESET);
			assertNotNull(refs, "rowsType/xs:choice must exist");

			boolean hasRow = false, hasGroup = false, hasGroupfoot = false;
			for (int i = 0; i < refs.getLength(); i++) {
				String name = refs.item(i).getNodeValue();
				if ("row".equals(name)) hasRow = true;
				else if ("group".equals(name)) hasGroup = true;
				else if ("groupfoot".equals(name)) hasGroupfoot = true;
			}
			assertTrue(hasRow, "rowsType must allow <row> (sanity)");
			assertTrue(hasGroup, "rowsType must allow <group> (sanity)");
			assertTrue(hasGroupfoot,
					"ZK-6080: rowsType must list <xs:element ref=\"groupfoot\" /> as a valid child");
		}
	}

	@Nested
	class ComponentDeclarations {
		private static final Pattern COMPONENT_NAME =
				Pattern.compile("<component-name>\\s*([^<\\s]+)\\s*</component-name>");
		private static String _xsdText;
		private static Set<String> _langComponentNames;
		private static Set<String> _anyGroup;
		private static Set<String> _anyGroupSingle;

		// Reachable only from the parent content models that may hold them, never from a generic group.
		private static final Set<String> PARENT_ONLY = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
				"absolutechildren", "anchorchildren", "area", "auxhead", "auxheader", "bandpopup",
				"breadcrumbitem", "caption", "carouselitem", "center", "column", "columns", "comboitem",
				"east", "foot", "footer", "listcell", "listfoot", "listfooter", "listhead", "listheader",
				"listitem", "menu", "menuitem", "menuseparator", "north", "panelchildren",
				"row", "rows", "south", "splitter", "tab", "tabpanel", "tabpanels", "tabs", "track",
				"treecell", "treechildren", "treecol", "treecols", "treefoot", "treefooter", "treeitem",
				"treerow", "west")));

		// In lang.xml but carrying no xs:element declaration: a doc sample, the macro base, the region base.
		private static final Set<String> UNDECLARED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
				"foo", "macro", "layoutregion")));

		// Components reachable from neither group. Empty — ZK-6081 closed the last two. A name added here must be
		// a deliberate, documented gap, not a way to quiet everyLangXmlComponentIsReachableFromBothGroups.
		private static final Set<String> KNOWN_UNREACHABLE = Collections.emptySet();

		@BeforeAll
		static void initGroups() throws Exception {
			_xsdText = Files.readString(xsdPath("zul.xsd"));

			Set<String> names = new LinkedHashSet<>();
			Matcher m = COMPONENT_NAME.matcher(Files.readString(zkDir().resolve("zul/src/main/resources/metainfo/zk/lang.xml")));
			while (m.find())
				names.add(m.group(1));
			_langComponentNames = Collections.unmodifiableSet(names);

			_anyGroup = groupMembers("anyGroup");
			_anyGroupSingle = groupMembers("anyGroupSingle");
		}

		// The element refs listed INSIDE one named xs:group — a ref anywhere else in the file does not count.
		private static Set<String> groupMembers(String groupName) {
			Matcher group = Pattern.compile(
					"<xs:group\\s+name=\"" + Pattern.quote(groupName) + "\"\\s*>(.*?)</xs:group>",
					Pattern.DOTALL).matcher(_xsdText);
			if (!group.find())
				throw new IllegalStateException("zul.xsd declares no <xs:group name=\"" + groupName + "\">");
			Set<String> refs = new LinkedHashSet<>();
			Matcher m = Pattern.compile("<xs:element\\s+ref=\"([^\"]+)\"").matcher(group.group(1));
			while (m.find())
				refs.add(m.group(1));
			return Collections.unmodifiableSet(refs);
		}

		private static boolean isDeclared(String name) {
			return Pattern.compile("<xs:element\\s+name=\"" + Pattern.quote(name) + "\"").matcher(_xsdText).find();
		}

		// The seven new components: reachable, childable where they render children, EL-tolerant attributes.

		private static final String[] ZK6097_COMPONENTS = {
				"avatar", "avatargroup", "badge", "breadcrumb", "carousel", "chip", "confirmpopup" };

		@Nested
		class GroupRefTests {
			@Test
			public void anyGroupAcceptsEveryNewComponent() {
				for (String name : ZK6097_COMPONENTS)
					assertDoesNotThrow(() -> validate(zul("<div>\n  <" + name + "/>\n</div>")),
							"div (anyGroup) should accept <" + name + ">");
			}

			@Test
			public void anyGroupSingleAcceptsEveryNewComponent() {
				for (String name : ZK6097_COMPONENTS)
					assertDoesNotThrow(() -> validate(zul(
							"<borderlayout>\n  <center>\n    <" + name + "/>\n  </center>\n</borderlayout>")),
							"center (anyGroupSingle) should accept <" + name + ">");
			}

			@Test
			public void layoutRegionAcceptsBreadcrumb() {
				assertDoesNotThrow(() -> validate(zul(
						"<borderlayout>\n"
						+ "  <north>\n"
						+ "    <breadcrumb>\n"
						+ "      <breadcrumbitem label=\"Home\" href=\"/\"/>\n"
						+ "      <breadcrumbitem label=\"Here\"/>\n"
						+ "    </breadcrumb>\n"
						+ "  </north>\n"
						+ "</borderlayout>"
				)), "north (layoutRegionType) should accept a breadcrumb");
			}

			@Test
			public void parentOnlyItemsStayOutOfAnyGroup() {
				assertThrows(SAXException.class, () -> validate(zul("<div>\n  <carouselitem/>\n</div>")),
						"carouselitem is parent-only and must not be reachable from div");
				assertThrows(SAXException.class, () -> validate(zul("<div>\n  <breadcrumbitem/>\n</div>")),
						"breadcrumbitem is parent-only and must not be reachable from div");
			}

			@Test
			public void parentOnlyItemsAreStillReachableFromTemplateAndZk() {
				// Parent-only keeps them out of anyGroup, so templateType and zkType are the only two places left that
				// can name them — and templating a carousel's slides is the documented way to bind one to a model.
				for (String name : new String[] { "breadcrumbitem", "carouselitem" }) {
					assertDoesNotThrow(() -> validate(zul(
							"<template name=\"model\">\n  <" + name + "/>\n</template>")),
							"template should accept <" + name + ">");
					assertDoesNotThrow(() -> validate(zul("<" + name + "/>")),
							"zk (zkType) should accept a bare <" + name + ">");
				}
			}
		}

		@Nested
		class ContentModelTests {
			@Test
			public void leafComponentsAcceptBaseGroup() {
				assertDoesNotThrow(() -> validate(zul(
						"<avatar>\n  <custom-attributes tone=\"muted\"/>\n</avatar>")),
						"avatar should accept baseGroup meta-elements");
				assertDoesNotThrow(() -> validate(zul(
						"<chip label=\"Tag\">\n  <custom-attributes tone=\"muted\"/>\n</chip>")),
						"chip should accept baseGroup meta-elements");
				assertDoesNotThrow(() -> validate(zul(
						"<confirmpopup>\n  <attribute name=\"onOK\">doIt();</attribute>\n</confirmpopup>")),
						"confirmpopup should accept baseGroup meta-elements");
				assertDoesNotThrow(() -> validate(zul(
						"<breadcrumb>\n"
						+ "  <breadcrumbitem label=\"Home\">\n"
						+ "    <custom-attributes tone=\"muted\"/>\n"
						+ "  </breadcrumbitem>\n"
						+ "</breadcrumb>")),
						"breadcrumbitem should accept baseGroup meta-elements");
			}

			@Test
			public void carouselAcceptsBaseGroupBesideItsItems() {
				assertDoesNotThrow(() -> validate(zul(
						"<carousel>\n"
						+ "  <attribute name=\"onSelect\">log();</attribute>\n"
						+ "  <custom-attributes tone=\"muted\"/>\n"
						+ "  <carouselitem/>\n"
						+ "  <carouselitem/>\n"
						+ "</carousel>"
				)), "carousel should accept attribute/custom-attributes beside its carouselitems");
			}

			@Test
			public void breadcrumbAcceptsBaseGroupBesideItsItems() {
				assertDoesNotThrow(() -> validate(zul(
						"<breadcrumb>\n"
						+ "  <custom-attributes tone=\"muted\"/>\n"
						+ "  <breadcrumbitem label=\"Home\"/>\n"
						+ "  <breadcrumbitem label=\"Here\"/>\n"
						+ "</breadcrumb>"
				)), "breadcrumb should accept custom-attributes beside its breadcrumbitems");
			}

			@Test
			public void avatargroupAcceptsBaseGroupBesideItsItems() {
				assertDoesNotThrow(() -> validate(zul(
						"<avatargroup maxItems=\"3\">\n"
						+ "  <variables who=\"team\"/>\n"
						+ "  <avatar label=\"A\"/>\n"
						+ "  <avatar label=\"B\"/>\n"
						+ "</avatargroup>"
				)), "avatargroup should accept variables beside its avatars");
			}

			@Test
			public void carouselitemHoldsRealComponents() {
				assertDoesNotThrow(() -> validate(zul(
						"<carousel width=\"320px\" height=\"160px\">\n"
						+ "  <carouselitem>\n"
						+ "    <div sclass=\"carousel-slide\">Slide 1</div>\n"
						+ "  </carouselitem>\n"
						+ "  <carouselitem>\n"
						+ "    <label value=\"Slide 2\"/>\n"
						+ "  </carouselitem>\n"
						+ "</carousel>"
				)), "carouselitem is childable and the fixtures put a div in a slide");
			}

			@Test
			public void badgeWrapsRealComponents() {
				assertDoesNotThrow(() -> validate(zul(
						"<badge count=\"3\" placement=\"top_right\">\n"
						+ "  <button label=\"TR\"/>\n"
						+ "</badge>"
				)), "badge in wrap mode renders the component it decorates as its child");
			}
		}

		@Nested
		class EnumAttrTests {
			@Test
			public void enumeratedAttributesAcceptEl() {
				assertDoesNotThrow(() -> validate(zul(
						"<confirmpopup severity=\"${vm.sev}\" placement=\"${vm.place}\""
						+ " defaultFocus=\"${vm.focus}\"/>")),
						"confirmpopup severity/placement/defaultFocus should accept EL");
				assertDoesNotThrow(() -> validate(zul("<carousel effect=\"${vm.effect}\"/>")),
						"carousel effect should accept EL");
				assertDoesNotThrow(() -> validate(zul(
						"<chip severity=\"${vm.sev}\" size=\"${vm.size}\"/>")),
						"chip severity/size should accept EL");
				assertDoesNotThrow(() -> validate(zul(
						"<badge severity=\"${vm.sev}\" placement=\"${vm.place}\"/>")),
						"badge severity/placement should accept EL");
				assertDoesNotThrow(() -> validate(zul(
						"<avatar shape=\"${vm.shape}\" size=\"${vm.size}\"/>")),
						"avatar shape/size should accept EL");
				assertDoesNotThrow(() -> validate(zul(
						"<avatargroup size=\"${vm.size}\" shape=\"${vm.shape}\"/>")),
						"avatargroup size/shape should accept EL");
			}

			@Test
			public void enumeratedAttributesAcceptBindingAnnotations() {
				assertDoesNotThrow(() -> validate(zul(
						"<chip severity=\"@load(vm.sev)\" size=\"@load(vm.size)\"/>")),
						"chip severity/size should accept @load bindings");
				assertDoesNotThrow(() -> validate(zul(
						"<avatargroup shape=\"@load(vm.shape)\"/>")),
						"avatargroup shape should accept @load bindings");
			}

			@Test
			public void enumeratedAttributesStillAcceptLiteralTokens() {
				assertDoesNotThrow(() -> validate(zul(
						"<confirmpopup severity=\"warning\" placement=\"bottom\" defaultFocus=\"cancel\"/>")),
						"confirmpopup literal tokens should still validate");
				assertDoesNotThrow(() -> validate(zul(
						"<carousel effect=\"fade\"/>\n"
						+ "<chip severity=\"error\" size=\"medium\"/>\n"
						+ "<badge severity=\"info\" placement=\"bottom_left\"/>\n"
						+ "<avatar shape=\"square\" size=\"large\"/>\n"
						+ "<avatargroup size=\"small\" shape=\"circle\"/>")),
						"literal tokens should still validate across the wave");
			}

			@Test
			public void unionWidensEnumeratedAttributesToAnyToken() {
				// Deliberate loss: the annotationType member that unblocks EL also lets nonsense
				// tokens through, so the Java setter is the only real gate on these attributes.
				assertDoesNotThrow(() -> validate(zul("<avatar shape=\"triangle\"/>")),
						"union types trade token checking for EL support");
				assertDoesNotThrow(() -> validate(zul("<chip size=\"gigantic\"/>")),
						"union types trade token checking for EL support");
			}
		}

		// Parity guard over the CE xul/html lang.xml only — EE components in anyGroup are out of its reach.

		@Nested
		class LangXsdParityTests {

			@Test
			public void ceLangXmlWasActuallyLoaded() {
				assertTrue(_langComponentNames.size() > 100,
						"expected the CE xul/html lang.xml, got " + _langComponentNames.size() + " names");
				assertTrue(_langComponentNames.containsAll(Arrays.asList("listbox", "window", "carousel")),
						"loaded lang.xml is missing well-known CE components");
			}

			@Test
			public void everyLangXmlComponentIsReachableFromBothGroups() {
				List<String> gaps = new ArrayList<>();
				for (String name : _langComponentNames) {
					if (PARENT_ONLY.contains(name) || UNDECLARED.contains(name)
							|| KNOWN_UNREACHABLE.contains(name))
						continue;
					boolean inAny = _anyGroup.contains(name);
					boolean inSingle = _anyGroupSingle.contains(name);
					if (!inAny || !inSingle)
						gaps.add(name + " missing from " + (inAny ? "anyGroupSingle"
								: inSingle ? "anyGroup" : "anyGroup and anyGroupSingle"));
				}
				assertTrue(gaps.isEmpty(),
						"declared in lang.xml but not a member of both zul.xsd element groups: " + gaps);
			}

			@Test
			public void exemptionsHaveNotGoneStale() {
				List<String> stale = new ArrayList<>();
				for (String name : PARENT_ONLY)
					if (_anyGroup.contains(name) && _anyGroupSingle.contains(name))
						stale.add(name + " is in both groups now");
				for (String name : UNDECLARED)
					if (isDeclared(name))
						stale.add(name + " has an xs:element declaration now");
				for (String name : KNOWN_UNREACHABLE)
					if (_anyGroup.contains(name) && _anyGroupSingle.contains(name))
						stale.add(name + " is reachable now, the gap is closed");
				List<String> exempt = new ArrayList<>(PARENT_ONLY);
				exempt.addAll(UNDECLARED);
				exempt.addAll(KNOWN_UNREACHABLE);
				for (String name : exempt)
					if (!_langComponentNames.contains(name))
						stale.add(name + " is not a CE lang.xml component any more");
				assertTrue(stale.isEmpty(), "drop these exemptions from the guard: " + stale);
			}
		}
	}

	// zul.xsd — the responsive attributes must accept EL / data binding, the way
	// every other constrained ZUL attribute does (union with annotationType).
	@Nested
	class ResponsiveAttributes {
		@Test
		public void responsiveAcceptsLiteral() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsive=\"stacking\"/>")));
		}

		@Test
		public void responsiveAcceptsEl() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsive=\"${vm.mode}\"/>")),
					"responsive must accept an EL expression");
		}

		@Test
		public void responsiveAcceptsBindingAnnotation() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsive=\"@load(vm.mode)\"/>")),
					"responsive must accept a data-binding annotation");
		}

		@Test
		public void responsiveColumnsAcceptsLiteral() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsiveColumns=\"sm-1 md-none\"/>")));
		}

		@Test
		public void responsiveColumnsAcceptsEl() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsiveColumns=\"${vm.cols}\"/>")),
					"responsiveColumns must accept an EL expression");
		}

		@Test
		public void responsiveColumnsAcceptsBindingAnnotation() {
			assertDoesNotThrow(() -> validate(zul("<listbox responsiveColumns=\"@load(vm.cols)\"/>")),
					"responsiveColumns must accept a data-binding annotation");
		}

		@Test
		public void gridResponsiveAcceptsBindingAnnotation() {
			assertDoesNotThrow(() -> validate(zul("<grid responsive=\"@load(vm.mode)\"/>")),
					"grid responsive must accept a data-binding annotation");
		}

		@Test
		public void gridResponsiveColumnsAcceptsBindingAnnotation() {
			assertDoesNotThrow(() -> validate(zul("<grid responsiveColumns=\"@load(vm.cols)\"/>")),
					"grid responsiveColumns must accept a data-binding annotation");
		}
	}
}
