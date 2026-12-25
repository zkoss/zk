/* check-java-lint.test.mjs

        Purpose:
                Tests for scripts/check-java-lint.js.

        Description:

        History:
                Fri Dec 25 16:34:15 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { execFileSync } from 'node:child_process';
import { createRequire } from 'node:module';

const require = createRequire(import.meta.url);
const jl = require('./check-java-lint.js');

function initTempGitRepo() {
	const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-java-lint-'));
	const reportDir = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-java-lint-reports-'));
	const git = (...args) => execFileSync('git', ['-C', dir, ...args], {
		encoding: 'utf8',
		stdio: ['ignore', 'pipe', 'pipe'],
	});
	git('init', '-b', 'master');
	git('config', 'user.email', 'test@potix.com');
	git('config', 'user.name', 'Test');
	return {
		dir,
		git,
		write(rel, content) {
			const full = path.join(dir, rel);
			fs.mkdirSync(path.dirname(full), { recursive: true });
			fs.writeFileSync(full, content, 'utf8');
		},
		read(rel) {
			return fs.readFileSync(path.join(dir, rel), 'utf8');
		},
		commitAll(msg) {
			git('add', '-A');
			git('commit', '-m', msg);
		},
		// Writes each module's javac report from [file, line, category] warnings and returns the --report list.
		reports(byModule) {
			return Object.entries(byModule).map(([module, warnings]) => {
				const file = path.join(reportDir, `${module}.txt`);
				fs.writeFileSync(file, warnings.map(([rel, line, category]) =>
					`${path.join(dir, rel)}:${line}: warning: [${category}] found raw type: List\n\t\tList x;\n\t\t^\n`).join('')
					+ (warnings.length ? `${warnings.length} warnings\n` : ''), 'utf8');
				return { module, file };
			});
		},
		cleanup() {
			fs.rmSync(dir, { recursive: true, force: true });
			fs.rmSync(reportDir, { recursive: true, force: true });
		},
	};
}

const A = 'a/src/main/java/A.java';
const B = 'b/src/main/java/B.java';
const raw = (rel, n) => Array.from({ length: n }, (_, i) => [rel, i + 1, 'rawtypes']);

// master: module a with two rawtypes, module b with one, and their committed baseline.
function withBaseline(fn) {
	const repo = initTempGitRepo();
	try {
		repo.write(A, 'class A {}\n');
		repo.write(B, 'class B {}\n');
		const upd = jl.runUpdate(repo.dir, repo.reports({ a: raw(A, 2), b: raw(B, 1) }));
		assert.equal(upd.ok, true);
		repo.commitAll('seed');
		repo.git('checkout', '-q', '-b', 'topic');
		fn(repo);
	} finally {
		repo.cleanup();
	}
}

test('A javac report counts each warning in a source file of the module by category, one without a category too', () => {
	const text = [
		'/repo/a/src/A.java:3: warning: [rawtypes] found raw type: List',
		'\t\tList x;',
		'\t\t^',
		'  missing type arguments for generic class List<E>',
		'/repo/a/src/A.java:9: warning: [deprecation] f() in B has been deprecated',
		'/repo/a/src/A.java:12: warning: invoke(Object,Object[]) in A overrides invoke(Object,Object...); overriding method is missing \'...\'',
		'Note: Some input files use unchecked or unsafe operations.',
		'3 warnings',
	].join('\n');
	const found = jl.parseJavacReport('/repo', 'a', text);
	assert.deepEqual(found.map(f => f.key), ['javac:rawtypes', 'javac:deprecation', 'javac:uncategorized']);
	assert.deepEqual(found[0], { key: 'javac:rawtypes', file: 'a/src/A.java', line: 3, message: '[rawtypes] found raw type: List' });
});

test('A bracketed name starting with an upper-case letter is an Error Prone check; only its first line counts', () => {
	const found = jl.parseJavacReport('/repo', 'a', [
		'/repo/a/src/A.java:3: warning: [ClassCanBeStatic] Inner class is non-static but does not reference enclosing class',
		'\tprivate class Inner {',
		'\t        ^',
		'    (see https://errorprone.info/bugpattern/ClassCanBeStatic)',
		'  Did you mean \'private static class Inner {\'?',
		'/repo/a/src/A.java:9: warning: [rawtypes] found raw type: List',
		'/repo/a/src/A.java:11: warning: [dep-ann] deprecated item is not annotated with @Deprecated',
		'/repo/a/src/A.java:20: warning: [ReturnValueIgnored] Return value of \'valueOf\' must be used',
		'  Did you mean \'var unused = Integer.valueOf(1);\' or to remove this line?',
	].join('\n'));
	assert.deepEqual(found.map(f => `${f.key}@${f.line}`), [
		'errorprone:ClassCanBeStatic@3', 'javac:rawtypes@9', 'javac:dep-ann@11', 'errorprone:ReturnValueIgnored@20',
	]);
	assert.equal(found[0].message, '[ClassCanBeStatic] Inner class is non-static but does not reference enclosing class');
});

test('A warning with no location, in a jar or outside the module is not counted', () => {
	const found = jl.parseJavacReport('/repo', 'a', [
		'warning: [rawtypes] found raw type: Class',
		'warning: [path] bad path element "/cache/log4j.jar": no such file or directory',
		'/cache/mvel14.jar(/org/mvel/MVEL.class): warning: [classfile] Signature attribute introduced in version 49.0 class files is ignored',
		'/cache/el.jar(/org/apache/el/ExpressionFactoryImpl.class): warning: Cannot find annotation method \'value()\' in type \'ServiceProvider\'',
		'/repo/b/src/B.java:4: warning: [rawtypes] found raw type: List',
		'/elsewhere/a/src/C.java:4: warning: [rawtypes] found raw type: List',
		'/repo/a/src/A.java:4: warning: [rawtypes] found raw type: List',
	].join('\n'));
	assert.deepEqual(found.map(f => `${f.file}:${f.line}`), ['a/src/A.java:4']);
});

test('A warning in a file under a build/ directory is not counted', () => {
	const found = jl.parseJavacReport('/repo', 'stateless', [
		'/repo/stateless/build/generated/sources/annotationProcessor/java/main/X.java:4: warning: [rawtypes] found raw type: List',
		'/repo/stateless/src/main/java/build/Y.java:4: warning: [rawtypes] found raw type: List',
		'/repo/stateless/src/main/java/Z.java:4: warning: [rawtypes] found raw type: List',
	].join('\n'));
	assert.deepEqual(found.map(f => f.file), ['stateless/src/main/java/Z.java']);
});

const CHECKSTYLE_XML = [
	'<?xml version="1.0" encoding="UTF-8"?>',
	'<checkstyle version="10.18.1">',
	'<file name="/repo/a/src/A.java">',
	'<error line="7" column="5" severity="warning" message="Control variable &apos;i&apos; is modified." source="com.puppycrawl.tools.checkstyle.checks.coding.ModifiedControlVariableCheck"/>',
	'<error line="9" column="1" severity="warning" message="&apos;}&apos; at column 1 should be alone on a line." source="RightCurlyAlone"/>',
	'<error line="11" column="3" severity="info" message="Unnecessary parentheses around expression." source="com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck"/>',
	'<error line="12" column="3" severity="info" message="Private member name &apos;x&apos; must match pattern." source="MemberNamePrivate"/>',
	'<error line="13" column="3" severity="error" message="Avoid double brace initialization." source="com.puppycrawl.tools.checkstyle.checks.coding.AvoidDoubleBraceInitializationCheck"/>',
	'</file>',
	'<file name="/repo/a/src/Clean.java">',
	'</file>',
	'<file name="/repo/a/build/generated/G.java">',
	'<error line="1" column="1" severity="warning" message="m" source="com.puppycrawl.tools.checkstyle.checks.coding.ModifiedControlVariableCheck"/>',
	'</file>',
	'<file name="/repo/b/src/B.java">',
	'<error line="1" column="1" severity="warning" message="m" source="com.puppycrawl.tools.checkstyle.checks.coding.ModifiedControlVariableCheck"/>',
	'</file>',
	'</checkstyle>',
	'',
].join('\n');

test('A Checkstyle report counts each warning entry, keyed by the module id or else the check name; info and error entries do not count', () => {
	const found = jl.parseCheckstyleReport('/repo', 'a', CHECKSTYLE_XML);
	assert.deepEqual(found, [
		{ key: 'checkstyle:ModifiedControlVariable', file: 'a/src/A.java', line: 7, message: "[ModifiedControlVariable] Control variable 'i' is modified." },
		{ key: 'checkstyle:RightCurlyAlone', file: 'a/src/A.java', line: 9, message: "[RightCurlyAlone] '}' at column 1 should be alone on a line." },
	]);
});

test('A report ending in .xml is read as Checkstyle\'s, the others as javac\'s', () => {
	const repo = initTempGitRepo();
	try {
		const [javac] = repo.reports({ a: raw(A, 2) });
		const xml = javac.file.replace(/\.txt$/, '.xml');
		fs.writeFileSync(xml, CHECKSTYLE_XML.replaceAll('/repo/', `${repo.dir}/`), 'utf8');
		assert.equal(jl.runUpdate(repo.dir, [javac, { module: 'a', file: xml }]).ok, true);
		assert.equal(repo.read(jl.BASELINE_REL),
			'{\n  "a": {"checkstyle:ModifiedControlVariable":1,"checkstyle:RightCurlyAlone":1,"javac:rawtypes":2}\n}\n');
	} finally {
		repo.cleanup();
	}
});

test('--update writes the canonical baseline: modules and checks sorted, zero counts left out', () => {
	const repo = initTempGitRepo();
	try {
		const reports = repo.reports({
			b: [[B, 1, 'unchecked'], [B, 2, 'rawtypes']],
			a: raw(A, 2),
			c: [],
		});
		reports.push(...repo.reports({ 'a-extra': [] }));
		const upd = jl.runUpdate(repo.dir, reports);
		assert.equal(upd.ok, true);
		assert.equal(repo.read(jl.BASELINE_REL), [
			'{',
			'  "a": {"javac:rawtypes":2},',
			'  "b": {"javac:rawtypes":1,"javac:unchecked":1}',
			'}',
			'',
		].join('\n'));
		repo.commitAll('seed');
		assert.equal(jl.runCheck(repo.dir, reports, 'HEAD').ok, true);
	} finally {
		repo.cleanup();
	}
});

test('A rise fails naming the module, check, actual and baseline, and the findings in the changed files', () => {
	withBaseline(repo => {
		const N = 'a/src/main/java/N.java';
		repo.write(N, 'class N {}\n');
		const res = jl.runCheck(repo.dir, repo.reports({ a: [...raw(A, 2), [N, 7, 'rawtypes']], b: raw(B, 1) }), 'master');
		assert.equal(res.ok, false);
		const out = res.errors.join('\n');
		assert.match(out, /^a: javac:rawtypes 3 is above the baseline 2\n {4}a\/src\/main\/java\/N\.java:7: \[rawtypes\] found raw type: List$/m);
		assert.doesNotMatch(out, /A\.java:/);
		assert.match(out, /checkJavaLint -PjavaLintUpdate/);
	});
});

test('A rise in no changed file lists the first findings of the check', () => {
	withBaseline(repo => {
		const res = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 25), b: raw(B, 1) }), 'master');
		const out = res.errors.join('\n');
		assert.match(out, /a: javac:rawtypes 25 is above the baseline 2/);
		assert.match(out, /A\.java:20: /);
		assert.doesNotMatch(out, /A\.java:21: /);
		assert.match(out, /\(and 5 more\)/);
	});
});

test('A module or a check missing from the baseline counts as 0', () => {
	withBaseline(repo => {
		const C = 'c/src/main/java/C.java';
		const out = jl.runCheck(repo.dir, repo.reports({ a: [...raw(A, 2), [A, 5, 'cast']], b: raw(B, 1), c: raw(C, 1) }), 'master')
			.errors.join('\n');
		assert.match(out, /^a: javac:cast 1 is above the baseline 0$/m);
		assert.match(out, /^c: javac:rawtypes 1 is above the baseline 0$/m);
	});
});

test('A drop in a module the branch leaves alone passes', () => {
	withBaseline(repo => {
		repo.write(B, 'class B { }\n');
		repo.commitAll('touch b only');
		const res = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }), 'master');
		assert.equal(res.ok, true, res.errors.join('\n'));
	});
});

test('A drop in a module the branch changes fails, committed or in the working tree', () => {
	withBaseline(repo => {
		const reports = repo.reports({ a: raw(A, 1), b: raw(B, 1) });
		repo.write(A, 'class A { }\n');
		const refused = () => assert.match(jl.runCheck(repo.dir, reports, 'master').errors.join('\n'),
			/a: javac:rawtypes 1 is below the baseline 2[\s\S]*checkJavaLint -PjavaLintUpdate" to lower/);
		refused();
		repo.commitAll('touch a');
		refused();
	});
});

test('A new untracked file touches its module', () => {
	withBaseline(repo => {
		repo.write('a/src/main/java/N.java', 'class N {}\n');
		assert.match(jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }), 'master').errors.join('\n'),
			/a: javac:rawtypes 1 is below the baseline 2/);
	});
});

test('A drop fails when the branch changes the module\'s baseline entry', () => {
	withBaseline(repo => {
		repo.write(jl.BASELINE_REL, jl.formatBaseline({ a: { 'javac:rawtypes': 2, 'javac:cast': 1 }, b: { 'javac:rawtypes': 1 } }));
		repo.commitAll('edit the entry of a');
		const out = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }), 'master').errors.join('\n');
		assert.match(out, /a: javac:rawtypes 1 is below the baseline 2/);
		assert.match(out, /a: javac:cast 0 is below the baseline 1/);
	});
});

test('A base without a baseline file excuses no drop', () => {
	const repo = initTempGitRepo();
	try {
		repo.write(A, 'class A {}\n');
		repo.commitAll('seed');
		repo.git('checkout', '-q', '-b', 'topic');
		jl.runUpdate(repo.dir, repo.reports({ a: raw(A, 2) }));
		repo.commitAll('first baseline');
		assert.match(jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1) }), 'master').errors.join('\n'),
			/a: javac:rawtypes 1 is below the baseline 2/);
	} finally {
		repo.cleanup();
	}
});

test('Without --base, the nearest master on upstream is the base: a committed drop in a changed module fails', () => {
	withBaseline(repo => {
		repo.git('update-ref', 'refs/remotes/upstream/master', 'master');
		repo.write(A, 'class A { }\n');
		repo.commitAll('touch a');
		const res = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }));
		assert.equal(res.base, 'refs/remotes/upstream/master');
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /a: javac:rawtypes 1 is below the baseline 2/);
	});
});

test('An explicit --base is honoured over the upstream branch', () => {
	withBaseline(repo => {
		repo.git('update-ref', 'refs/remotes/upstream/master', 'master');
		repo.write(A, 'class A { }\n');
		repo.commitAll('touch a');
		const res = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }), 'HEAD');
		assert.equal(res.ok, true, res.errors.join('\n'));
	});
});

test('Without --base and with no master or N.N branch, HEAD is the base and a note says so', () => {
	const repo = initTempGitRepo();
	try {
		repo.write(A, 'class A {}\n');
		jl.runUpdate(repo.dir, repo.reports({ a: raw(A, 2) }));
		repo.commitAll('seed');
		repo.git('branch', '-m', 'master', 'topic');
		repo.write(A, 'class A { }\n');
		repo.commitAll('touch a');
		const res = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1) }));
		assert.equal(res.ok, true, res.errors.join('\n'));
		assert.match(res.note, /HEAD/);
	} finally {
		repo.cleanup();
	}
});

test('A change to what decides the counts excuses no drop in an untouched module', () => {
	for (const rel of ['build.gradle', 'config/errorprone/checks-off.txt', 'config/checkstyle/checkstyle.xml',
		'config/checkstyle/suppressions.xml', 'scripts/check-java-lint.js']) {
		withBaseline(repo => {
			repo.git('checkout', '-q', 'master');
			repo.write(rel, 'seed\n');
			repo.commitAll(`add ${rel}`);
			repo.git('checkout', '-q', '-B', 'topic');
			repo.write(rel, 'changed\n');
			const out = jl.runCheck(repo.dir, repo.reports({ a: raw(A, 1), b: raw(B, 1) }), 'master').errors.join('\n');
			assert.match(out, /a: javac:rawtypes 1 is below the baseline 2[\s\S]*-PjavaLintUpdate" to lower/, rel);
		});
	}
});

test('A malformed or non-canonical baseline fails the check', () => {
	withBaseline(repo => {
		const reports = repo.reports({ a: raw(A, 2), b: raw(B, 1) });
		repo.write(jl.BASELINE_REL, '{"a": {"javac:rawtypes": "2"}}\n');
		assert.match(jl.runCheck(repo.dir, reports, 'master').errors.join('\n'), /invalid count for "a" "javac:rawtypes"/);
		repo.write(jl.BASELINE_REL, JSON.stringify({ a: { 'javac:rawtypes': 2 }, b: { 'javac:rawtypes': 1 } }, null, 2) + '\n');
		assert.match(jl.runCheck(repo.dir, reports, 'master').errors.join('\n'), /not canonically formatted/);
	});
});

test('CLI main: 0 on a pass, 1 on a failure, 2 without a report, with a missing one or on a bad option', () => {
	const saved = { error: console.error, log: console.log };
	console.error = () => {};
	console.log = () => {};
	try {
		withBaseline(repo => {
			const args = reports => ['--root', repo.dir, '--base', 'master', ...reports.flatMap(r => ['--report', `${r.module}=${r.file}`])];
			assert.equal(jl.main(args(repo.reports({ a: raw(A, 2), b: raw(B, 1) }))), 0);
			assert.equal(jl.main(args(repo.reports({ a: raw(A, 3), b: raw(B, 1) }))), 1);
			assert.equal(jl.main(['--root', repo.dir]), 2);
			assert.equal(jl.main(args([{ module: 'a', file: path.join(repo.dir, 'none.txt') }])), 2);
			assert.equal(jl.main(['--report', 'a']), 2);
			assert.equal(jl.main(['--bogus']), 2);
		});
	} finally {
		console.error = saved.error;
		console.log = saved.log;
	}
});
