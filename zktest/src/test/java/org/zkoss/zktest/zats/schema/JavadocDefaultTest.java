/* JavadocDefaultTest.java

		Purpose:

		Description:

		History:
				Mon Dec 21 15:50:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.schema;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.zkoss.zktest.zats.schema.SchemaChecks.assertMatchesBaseline;
import static org.zkoss.zktest.zats.schema.SchemaChecks.zkDir;
import static org.zkoss.zktest.zats.schema.SchemaChecks.zkcmlDir;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SchemaOnly")
public class JavadocDefaultTest {
	private static final String[] CE_MODULES = {"zcommon", "zweb", "zk", "zul", "zhtml", "zkbind"};
	private static final String[] EE_MODULES = {"zkex", "zkmax", "zuti"};
	private static final Pattern MEMBER = Pattern.compile("/\\*\\*((?:(?!\\*/).)*?)\\*/\\s*(?:@\\w+(?:\\([^)]*\\))?\\s*)*"
			+ "[\\w<>\\[\\],.?\\s]+?\\s+(\\w+)\\s*\\(([^)]*)\\)", Pattern.DOTALL);
	private static final Pattern DEFAULT = Pattern.compile("Default:\\s*(.*?)(?:\\n\\s*\\*\\s*\\n|\\n\\s*\\*\\s*(?:@|<p>)|$)", Pattern.DOTALL);
	private static final Pattern LITERAL = Pattern.compile("(?:<code>|\\{@code\\s+)?(true|false|null|-?\\d+(?:\\.\\d+)?|\"[^\"]*\")(?:</code>|\\})?\\s*(?:[.;,]?\\s*(?:</p>)?|\\(.*|\\.\\s.*|--?\\s.*|(?<!\"(?:</code>|\\})?)[,;]\\s.*)");

	// A Javadoc "Default: <literal>" must equal the annotation default or what the getter returns on a new instance; for a type that
	// cannot be instantiated one subclass or implementation returning it is enough, as another may change it. What cannot be read is skipped.
	@Test
	public void defaultLiteralsMatchTheGetters() throws IOException {
		Set<String> found = new TreeSet<>();
		Set<String> compared = new TreeSet<>();
		List<Path> roots = Stream.of(CE_MODULES).map(module -> zkDir().resolve(module + "/src/main/java")).collect(Collectors.toList());
		if (zkcmlDir() != null)
			Stream.of(EE_MODULES).map(module -> zkcmlDir().resolve(module + "/src/main/java")).forEach(roots::add);
		Map<Path, Class<?>> types = new LinkedHashMap<>();
		for (Path root : roots) {
			try (Stream<Path> walk = Files.walk(root)) {
				for (Path file : walk.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList())) {
					String type = root.relativize(file).toString().replaceAll("\\.java$", "").replace('\\', '/').replace('/', '.');
					try {
						types.put(file, Class.forName(type, false, getClass().getClassLoader()));
					} catch (ClassNotFoundException | LinkageError ignore) {
					}
				}
			}
		}
		List<Class<?>> concrete = types.values().stream().filter(c -> !Modifier.isAbstract(c.getModifiers())).collect(Collectors.toList());
		for (Path root : roots) {
			int checked = 0;
			for (Map.Entry<Path, Class<?>> entry : types.entrySet()) {
				if (!entry.getKey().startsWith(root))
					continue;
				Class<?> clazz = entry.getValue();
				String source = Files.readString(entry.getKey());
				for (Matcher m = MEMBER.matcher(source); m.find(); ) {
					Matcher d = DEFAULT.matcher(m.group(1));
					if (!d.find())
						continue;
					Matcher literal = LITERAL.matcher(d.group(1).replaceAll("\\s*\\n\\s*\\*?\\s*", " ").trim());
					if (!literal.matches())
						continue;
					Set<String> actual = actualDefaults(clazz, m.group(2), m.group(3).trim(), concrete);
					if (actual.isEmpty())
						continue;
					checked++;
					compared.add(clazz.isAnnotation() ? "annotation" : clazz.isInterface() ? "interface" : Modifier.isAbstract(clazz.getModifiers()) ? "abstract" : "concrete");
					if (actual.stream().noneMatch(value -> same(literal.group(1), value)))
						found.add("javadoc-default." + clazz.getName() + "#" + m.group(2) + " doc=" + literal.group(1) + " read=\"" + String.join("\", \"", actual) + "\"");
				}
			}
			assertTrue(checked > 0, "no Default: literal was compared under " + root);
		}
		assertTrue(compared.containsAll(List.of("abstract", "annotation", "interface")), "Default: literals were compared only for " + compared);
		assertMatchesBaseline("javadoc-default.", found, key -> true);
	}

	// Empty when it is not an annotation member, a getter or a one-argument setter, or when no public getter can be called.
	private static Set<String> actualDefaults(Class<?> clazz, String member, String params, List<Class<?>> concrete) {
		Set<String> values = new TreeSet<>();
		List<String> getters;
		if (params.isEmpty() && (clazz.isAnnotation() || member.startsWith("is") || member.startsWith("get")))
			getters = List.of(member);
		else if (!params.isEmpty() && !params.contains(",") && member.startsWith("set"))
			getters = List.of("is" + member.substring(3), "get" + member.substring(3));
		else
			return values;
		for (String getter : getters) {
			Method declared;
			try {
				declared = clazz.getMethod(getter);
			} catch (NoSuchMethodException | LinkageError e) {
				continue;
			}
			if (clazz.isAnnotation()) {
				Object value = declared.getDefaultValue();
				values.add(value == null ? "no default" : String.valueOf(value));
				return values;
			}
			for (Class<?> candidate : Modifier.isAbstract(clazz.getModifiers()) || clazz.getConstructors().length == 0 ? concrete : List.<Class<?>>of(clazz)) {
				if (!clazz.isAssignableFrom(candidate))
					continue;
				try {
					Method method = candidate.getMethod(getter);
					// An overriding subclass documents its own default; an interface default method is read through its implementations.
					if (clazz.isInterface() || Modifier.isAbstract(declared.getModifiers()) || method.equals(declared))
						values.add(String.valueOf(method.invoke(candidate.getConstructor().newInstance())));
				} catch (ReflectiveOperationException | LinkageError ignore) {
				}
			}
			break;
		}
		return values;
	}

	private static boolean same(String documented, String actual) {
		String expected = documented.startsWith("\"") ? documented.substring(1, documented.length() - 1) : documented;
		if (expected.equals(actual))
			return true;
		try {
			return Double.parseDouble(expected) == Double.parseDouble(actual);
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
