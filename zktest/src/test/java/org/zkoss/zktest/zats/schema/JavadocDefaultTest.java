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
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
	private static final String[] CE_MODULES = {"zcommon", "zweb", "zk", "zul", "zhtml"};
	private static final String[] EE_MODULES = {"zkex", "zkmax", "zuti"};
	private static final Pattern MEMBER = Pattern.compile("/\\*\\*((?:(?!\\*/).)*?)\\*/\\s*(?:@\\w+(?:\\([^)]*\\))?\\s*)*"
			+ "(?:public|protected)\\s+(?:(?:static|final|abstract|synchronized)\\s+)*[\\w<>\\[\\],.? ]+?\\s+(\\w+)\\s*\\(([^)]*)\\)", Pattern.DOTALL);
	private static final Pattern DEFAULT = Pattern.compile("Default:\\s*(.*?)(?:\\n\\s*\\*\\s*\\n|\\n\\s*\\*\\s*(?:@|<p>)|$)", Pattern.DOTALL);
	private static final Pattern LITERAL = Pattern.compile("(?:<code>|\\{@code\\s+)?(true|false|null|-?\\d+(?:\\.\\d+)?|\"[^\"]*\")(?:</code>|\\})?\\s*(?:[.;,]?\\s*(?:</p>)?|\\(.*|\\.\\s.*|--?\\s.*|(?<!\"(?:</code>|\\})?)[,;]\\s.*)");

	// A Javadoc "Default: <literal>" is compared with what the getter returns on a new instance; other defaults and what actualDefault cannot read are skipped.
	@Test
	public void defaultLiteralsMatchTheGetters() throws IOException {
		Set<String> found = new TreeSet<>();
		List<Path> roots = Stream.of(CE_MODULES).map(module -> zkDir().resolve(module + "/src/main/java")).collect(Collectors.toList());
		if (zkcmlDir() != null)
			Stream.of(EE_MODULES).map(module -> zkcmlDir().resolve(module + "/src/main/java")).forEach(roots::add);
		for (Path root : roots) {
			int checked = 0;
			List<Path> files;
			try (Stream<Path> walk = Files.walk(root)) {
				files = walk.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
			}
			for (Path file : files) {
				String type = root.relativize(file).toString().replaceAll("\\.java$", "").replace('\\', '/').replace('/', '.');
				String source = Files.readString(file);
				for (Matcher m = MEMBER.matcher(source); m.find(); ) {
					Matcher d = DEFAULT.matcher(m.group(1));
					if (!d.find())
						continue;
					Matcher literal = LITERAL.matcher(d.group(1).replaceAll("\\s*\\n\\s*\\*?\\s*", " ").trim());
					if (!literal.matches())
						continue;
					String actual = actualDefault(type, m.group(2), m.group(3).trim());
					if (actual == null)
						continue;
					checked++;
					if (!same(literal.group(1), actual))
						found.add("javadoc-default." + type + "#" + m.group(2) + " doc=" + literal.group(1));
				}
			}
			assertTrue(checked > 0, "no Default: literal was compared under " + root);
		}
		assertMatchesBaseline("javadoc-default.", found, key -> true);
	}

	// null when it is not a getter or one-argument setter, or when no public getter can be called on a new instance.
	private static String actualDefault(String type, String member, String params) {
		List<String> getters;
		if (params.isEmpty() && (member.startsWith("is") || member.startsWith("get")))
			getters = List.of(member);
		else if (!params.isEmpty() && !params.contains(",") && member.startsWith("set"))
			getters = List.of("is" + member.substring(3), "get" + member.substring(3));
		else
			return null;
		try {
			Class<?> clazz = Class.forName(type);
			Constructor<?> constructor = clazz.getConstructor();
			for (String getter : getters) {
				Method method;
				try {
					method = clazz.getMethod(getter);
				} catch (NoSuchMethodException e) {
					continue;
				}
				Object value = method.invoke(constructor.newInstance());
				return String.valueOf(value);
			}
		} catch (ReflectiveOperationException | LinkageError e) {
			return null;
		}
		return null;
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
