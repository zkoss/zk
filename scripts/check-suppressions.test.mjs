/* check-suppressions.test.mjs

        Purpose:
                Tests for scripts/check-suppressions.js.

        Description:

        History:
                Thu Dec 24 21:22:17 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { execFileSync, spawnSync } from 'node:child_process';
import { createRequire } from 'node:module';

const require = createRequire(import.meta.url);
const cs = require('./check-suppressions.js');

function initTempGitRepo() {
	const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-suppressions-'));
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
		cleanup() {
			fs.rmSync(dir, { recursive: true, force: true });
		},
	};
}

const bareLines = res => res.bare.map(b => b.line);

test('Each rule an eslint-disable directive names counts once, a directive naming none counts once', () => {
	const src = [
		'/* eslint-disable no-console, no-alert -- legacy page */',
		'foo(); // eslint-disable-line no-undef, no-unused-expressions, no-alert -- page global',
		'// eslint-disable-next-line -- whole line',
		'bar();',
		'/* eslint-disable */',
	].join('\n');
	const res = cs.countSuppressions('web/js/a.ts', src);
	assert.deepEqual(res.counts, { eslint: 7, checkstyle: 0 });
	assert.deepEqual(bareLines(res), [3, 5]);
});

test('A directive is bare when it names no rule or gives no reason; "-- reason" is accepted', () => {
	const src = [
		'// eslint-disable-next-line no-console',
		'console.log(1);',
		'// eslint-disable-next-line no-console --',
		'console.log(2);',
		'// eslint-disable-next-line no-console --  ',
		'console.log(3);',
		'// eslint-disable-next-line no-console - not a separator',
		'console.log(4);',
		'// eslint-disable-next-line no-console -- debug output the page asks for',
		'console.log(5);',
		'/* eslint-disable-next-line no-console --- a longer dash run */',
		'console.log(6);',
		'/* eslint-disable -- with a reason but no rule */',
	].join('\n');
	const res = cs.countSuppressions('a.js', src);
	assert.deepEqual(res.counts, { eslint: 7, checkstyle: 0 });
	assert.deepEqual(bareLines(res), [1, 3, 5, 7, 13]);
});

test('A line-comment eslint-disable, eslint-enable, a JSDoc and text inside a string are not counted', () => {
	const src = [
		'// eslint-disable no-console',
		'/* eslint-enable no-console */',
		'// eslint-enable',
		'/** eslint-disable no-console */',
		'// eslint-disabled-next-line no-console',
		"const s = '/* eslint-disable no-console */';",
		'const t = `// eslint-disable-line no-console`;',
		'const r = /\\/\\* eslint-disable no-alert \\*\\//;',
		'/* not a directive: eslint-disable no-console */',
	].join('\n');
	assert.deepEqual(cs.countSuppressions('a.ts', src).counts, { eslint: 0, checkstyle: 0 });
});

test('An eslint config comment counts each rule it sets to off or warn, bare without a reason', () => {
	const src = [
		'/* eslint no-debugger: "off" */',
		'/* eslint no-debugger: "warn", no-alert: 0 */',
		'/* eslint no-debugger: ["warn"], no-alert: [1, "x"] -- legacy page */',
		'/* eslint no-debugger:off, no-alert: error -- legacy page */',
		'/* eslint no-debugger: "error", no-alert: 2 */',
		'// eslint no-debugger: "off"',
		"const s = '/* eslint no-debugger: 0 */';",
		'/*',
		'	eslint no-console: 0 */',
	].join('\n');
	const res = cs.countSuppressions('a.ts', src);
	assert.deepEqual(res.counts, { eslint: 7, checkstyle: 0 });
	assert.deepEqual(bareLines(res), [1, 2, 8]);
});

test('Checkstyle: all, checkstyle:<name> and a check name count; javac names and comments or strings do not', () => {
	const src = [
		'package a;',
		'/** @SuppressWarnings("all") in a Javadoc */',
		'// @SuppressWarnings("checkstyle:MethodName")',
		'@SuppressWarnings("all")',
		'public class A {',
		'	@SuppressWarnings("checkstyle:MethodName")',
		'	void A_b() {}',
		'	@SuppressWarnings({"unchecked", "MethodName", "rawtypes"})',
		'	void c() {}',
		'	@SuppressWarnings(value = "HiddenFieldCheck")',
		'	void d(int x) {}',
		'	@java.lang.SuppressWarnings(value = {"serial", "checkstyle:anything"})',
		'	void e() {}',
		'	@SuppressWarnings("unchecked")',
		'	void f() {}',
		'	@SuppressWarnings({"unused", "null", "deprecation", "serial", "rawtypes"})',
		'	void g() {}',
		'	String s = "@SuppressWarnings(\\"all\\")";',
		'	/* @SuppressWarnings("all") */ int h;',
		'}',
	].join('\n');
	assert.deepEqual(cs.countSuppressions('a/A.java', src).counts, { eslint: 0, checkstyle: 5 });
});

test('Each <suppress> of config/checkstyle/suppressions.xml counts once, one inside an XML comment not', () => {
	const xml = [
		'<?xml version="1.0"?>',
		'<suppressions>',
		'	<!-- all packages: <suppress checks=".*" files="x"/> -->',
		'	<suppress checks=".*" files="Version\\.java"/>',
		'	<suppress',
		'		checks="RedundantImport" files="Html\\.java"/>',
		'</suppressions>',
	].join('\n');
	assert.deepEqual(cs.countSuppressions('config/checkstyle/suppressions.xml', xml).counts, { eslint: 0, checkstyle: 2 });
});

test('An XML comment opener that stripping one comment leaves behind is stripped too', () => {
	const xml = '<!<!---->-- <suppress checks=".*" files="x"/> -->';
	assert.deepEqual(cs.countSuppressions('config/checkstyle/suppressions.xml', xml).counts, { eslint: 0, checkstyle: 0 });
});

function seedRepo(repo) {
	repo.write('web/js/a.ts', [
		'// eslint-disable-next-line no-console -- page log',
		'console.log(1);',
		'// eslint-disable-next-line no-console',
		'console.log(2);',
		'',
	].join('\n'));
	repo.write('web/js/clean.ts', 'export const x = 1;\n');
	repo.write('src/b/B.java', 'package b;\n@SuppressWarnings({"checkstyle:MethodName", "unchecked"})\nclass B {}\n');
	repo.write('config/checkstyle/suppressions.xml', '<suppressions>\n\t<suppress checks=".*" files="a"/>\n\t<suppress checks=".*" files="b"/>\n</suppressions>\n');
	repo.commitAll('seed');
}

test('--update writes the canonical baseline; an equal tree passes', () => {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		const missing = cs.runCheck(repo.dir);
		assert.equal(missing.ok, false);
		assert.match(missing.errors.join('\n'), /config\/suppression-baseline\.json is missing; run ".*--update"/);

		const upd = cs.runUpdate(repo.dir);
		assert.equal(upd.ok, true, upd.errors.join('\n'));
		assert.equal(repo.read(cs.BASELINE_REL), [
			'{',
			'  "config/checkstyle/suppressions.xml": {"checkstyle":2},',
			'  "src/b/B.java": {"checkstyle":1},',
			'  "web/js/a.ts": {"eslint":2}',
			'}',
			'',
		].join('\n'));

		const res = cs.runCheck(repo.dir);
		assert.equal(res.ok, true, res.errors.join('\n'));
		assert.equal(res.filesInBaseline, 3);
	} finally {
		repo.cleanup();
	}
});

test('A rise fails naming file, key, baseline and actual, with the bare lines and the reason hint', () => {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		cs.runUpdate(repo.dir);
		repo.write('web/js/a.ts', repo.read('web/js/a.ts') + '/* eslint-disable no-alert */\n');
		repo.write('src/b/B.java', repo.read('src/b/B.java').replace('class B {}', 'class B {\n\t@SuppressWarnings("all")\n\tvoid c() {}\n}'));
		const res = cs.runCheck(repo.dir);
		assert.equal(res.ok, false);
		const out = res.errors.join('\n');
		assert.match(out, /web\/js\/a\.ts: eslint 3 is above the baseline 2/);
		assert.match(out, /web\/js\/a\.ts:5: new .*\/\* eslint-disable no-alert \*\//);
		assert.doesNotMatch(out, /web\/js\/a\.ts:3: /);
		assert.match(out, /-- <reason>/);
		assert.match(out, /src\/b\/B\.java: checkstyle 2 is above the baseline 1/);
	} finally {
		repo.cleanup();
	}
});

test('A drop, or a baseline file no longer present, fails asking for --update', () => {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		cs.runUpdate(repo.dir);
		repo.write('web/js/a.ts', 'console.log(1);\n');
		repo.git('rm', '-q', 'src/b/B.java');
		const res = cs.runCheck(repo.dir);
		assert.equal(res.ok, false);
		const out = res.errors.join('\n');
		assert.match(out, /web\/js\/a\.ts: eslint 0 is below the baseline 2/);
		assert.match(out, /src\/b\/B\.java: checkstyle 0 is below the baseline 1/);
		assert.match(out, /run ".*--update" to lower/i);
	} finally {
		repo.cleanup();
	}
});

// seedRepo with its baseline committed: web/js/a.ts holds one bare directive, at line 3.
function withBaseline(fn) {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		cs.runUpdate(repo.dir);
		repo.commitAll('baseline');
		fn(repo);
	} finally {
		repo.cleanup();
	}
}

const REASONED = '// eslint-disable-next-line no-console -- page log';
const BARE = '// eslint-disable-next-line no-console';

function assertRefused(repo, at) {
	const before = fs.existsSync(path.join(repo.dir, cs.BASELINE_REL)) ? repo.read(cs.BASELINE_REL) : undefined;
	const upd = cs.runUpdate(repo.dir);
	assert.equal(upd.ok, false, '--update accepted a new bare directive');
	assert.match(upd.errors.join('\n'), at);
	const after = fs.existsSync(path.join(repo.dir, cs.BASELINE_REL)) ? repo.read(cs.BASELINE_REL) : undefined;
	assert.equal(after, before);
}

test('A new bare directive is not offset by one removed or given a reason in another file', () => {
	withBaseline(repo => {
		repo.write('web/js/a.ts', repo.read('web/js/a.ts').replace(BARE + '\n', BARE + ' -- page log\n'));
		repo.write('web/js/clean.ts', `export const x = 1;\n${BARE}\n`);
		assertRefused(repo, /web\/js\/clean\.ts:2: new .*eslint-disable-next-line no-console/);
		assert.match(cs.runCheck(repo.dir).errors.join('\n'), /web\/js\/clean\.ts:2: new /);
	});
});

test('A bare directive swapped for another one in the same file is new', () => {
	withBaseline(repo => {
		repo.write('web/js/a.ts', `${REASONED}\nconsole.log(1);\nconsole.log(2);\n// eslint-disable-next-line no-undef\nx();\n`);
		const res = cs.runCheck(repo.dir);
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /web\/js\/a\.ts:4: new .*eslint-disable-next-line no-undef/);
		assert.match(res.errors.join('\n'), /-- <reason>/);
		assertRefused(repo, /web\/js\/a\.ts:4: new /);
	});
});

test('A hand-edited baseline does not let a new bare directive pass', () => {
	withBaseline(repo => {
		repo.write('web/js/a.ts', repo.read('web/js/a.ts') + '/* eslint-disable no-alert */\n');
		const baseline = repo.read(cs.BASELINE_REL);
		const raised = entry => baseline.replace(/("web\/js\/a\.ts": )\{[^}]*\}/, `$1${entry}`);
		repo.write(cs.BASELINE_REL, raised('{"eslint":3,"bare":2}'));
		assert.equal(cs.runCheck(repo.dir).ok, false);
		repo.write(cs.BASELINE_REL, raised('{"eslint":3}'));
		assert.match(cs.runCheck(repo.dir).errors.join('\n'), /web\/js\/a\.ts:5: new /);
	});
});

test('--update refuses a new bare directive when the baseline file was deleted', () => {
	withBaseline(repo => {
		repo.write('web/js/c.ts', `${REASONED}\nconsole.log(1);\n/* eslint-disable */\n`);
		repo.git('add', '-A');
		fs.rmSync(path.join(repo.dir, cs.BASELINE_REL));
		assertRefused(repo, /web\/js\/c\.ts:3: new /);

		repo.write('web/js/c.ts', `${REASONED}\nconsole.log(1);\n`);
		const ok = cs.runUpdate(repo.dir);
		assert.equal(ok.ok, true, ok.errors.join('\n'));
		assert.match(repo.read(cs.BASELINE_REL), /"web\/js\/c\.ts": \{"eslint":1\}/);
	});
});

test('A new config comment without a reason is refused', () => {
	withBaseline(repo => {
		repo.write('web/js/clean.ts', '/* eslint no-debugger: "off" */\nexport const x = 1;\n');
		assertRefused(repo, /web\/js\/clean\.ts:1: new .*no-debugger/);
	});
});

test('A bare directive moved within its file, or given a reason, passes', () => {
	withBaseline(repo => {
		repo.write('web/js/a.ts', `${BARE}\nconsole.log(2);\n\n${REASONED}\nconsole.log(1);\n`);
		const moved = cs.runCheck(repo.dir);
		assert.equal(moved.ok, true, moved.errors.join('\n'));

		repo.write('web/js/a.ts', `${REASONED}\nconsole.log(1);\n${BARE} -- page log\nconsole.log(2);\n`);
		const reasoned = cs.runCheck(repo.dir);
		assert.equal(reasoned.ok, true, reasoned.errors.join('\n'));
		assert.equal(cs.runUpdate(repo.dir).ok, true);
	});
});

test('A renamed file keeps its bare directives', () => {
	withBaseline(repo => {
		repo.git('mv', 'web/js/a.ts', 'web/js/renamed.ts');
		assert.equal(cs.runCheck(repo.dir).ok, false);
		const upd = cs.runUpdate(repo.dir);
		assert.equal(upd.ok, true, upd.errors.join('\n'));
		const text = repo.read(cs.BASELINE_REL);
		assert.match(text, /"web\/js\/renamed\.ts": \{"eslint":2\}/);
		assert.doesNotMatch(text, /web\/js\/a\.ts/);
		assert.equal(cs.runCheck(repo.dir).ok, true);
	});
});

// The "new" errors of web/js/n.ts after its committed lines `base` become `head`.
function newBare(base, head) {
	let found;
	withBaseline(repo => {
		repo.write('web/js/n.ts', base.join('\n') + '\n');
		repo.commitAll('base');
		repo.write('web/js/n.ts', head.join('\n') + '\n');
		found = cs.runCheck(repo.dir).errors.filter(e => e.includes(': new '));
	});
	return found;
}

const next = rules => `// eslint-disable-next-line ${rules}`.trimEnd();

test('Narrowing the rules of a bare directive is not new', () => {
	assert.deepEqual(newBare([next('no-console, no-alert'), 'f();'], [next('no-console'), 'f();']), []);
	assert.deepEqual(newBare([next(''), 'f();'], [next('no-console'), 'f();']), []);
	assert.deepEqual(newBare(['/* eslint no-console: 0, no-alert: "off" */'], ['/* eslint no-alert: "off" */']), []);
});

test('Narrowed bare directives are matched with the base ones as a whole, in either order', () => {
	for (const other of ['no-alert, no-undef', 'no-alert, no-undef, no-var']) {
		const base = [next('no-alert, no-console'), 'f();', next(other), 'g();'];
		for (const [first, second] of [['no-alert', 'no-console'], ['no-console', 'no-alert']]) {
			assert.deepEqual(newBare(base, [next(first), 'f();', next(second), 'g();']), [], `${other}: ${first} first`);
		}
	}
});

test('A head bare directive beyond what the base ones can cover together is new', () => {
	const base = [next('no-alert, no-console'), 'f();', next('no-alert, no-undef'), 'g();'];
	const head = [next('no-alert'), 'f();', next('no-console'), 'g();', next('no-undef'), 'h();'];
	const found = newBare(base, head);
	assert.equal(found.length, 1);
	assert.match(found[0], /n\.ts:5: /);
});

test('Widening or replacing the rules of a bare directive is new', () => {
	assert.equal(newBare([next('no-console'), 'f();'], [next('no-console, no-alert'), 'f();']).length, 1);
	assert.equal(newBare([next('no-console'), 'f();'], [next('no-undef'), 'f();']).length, 1);
	assert.equal(newBare([next('no-console'), 'f();'], [next(''), 'f();']).length, 1);
	assert.equal(newBare(['/* eslint no-console: 0 */'], ['/* eslint no-console: 0, no-alert: 0 */']).length, 1);
});

test('A narrowed bare directive with another label is new', () => {
	const found = newBare([next('no-console, no-alert'), 'f();'], ['f(); // eslint-disable-line no-console, no-alert']);
	assert.equal(found.length, 1);
});

test('One base bare directive covers only one head directive, the identical one first', () => {
	const two = newBare([next('no-console, no-alert'), 'f();'], [next('no-console'), 'f();', next('no-alert'), 'g();']);
	assert.equal(two.length, 1);
	assert.match(two[0], /n\.ts:3: /);
	const kept = newBare([next('no-console, no-alert'), 'f();'], [next('no-console'), 'f();', next('no-console, no-alert'), 'g();']);
	assert.equal(kept.length, 1);
	assert.match(kept[0], /n\.ts:1: /);
});

test('--base picks the revision the bare directives are compared with', () => {
	withBaseline(repo => {
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('web/js/clean.ts', `export const x = 1;\n${BARE}\n`);
		repo.write(cs.BASELINE_REL, cs.formatBaseline({
			...JSON.parse(repo.read(cs.BASELINE_REL)),
			'web/js/clean.ts': { eslint: 1 },
		}));
		repo.commitAll('topic');
		const silence = { error: console.error, log: console.log };
		console.error = console.log = () => {};
		try {
			assert.equal(cs.main(['--root', repo.dir]), 1);
			assert.equal(cs.main(['--root', repo.dir, '--base', 'HEAD^1']), 1);
			assert.equal(cs.main(['--root', repo.dir, '--base', 'HEAD']), 0);
			assert.equal(cs.main(['--root', repo.dir, '--base', 'no-such-rev']), 2);
			assert.equal(cs.main(['--root', repo.dir, '--base']), 2);
		} finally {
			Object.assign(console, silence);
		}
	});
});

// web/js/d.ts with three directives, far enough apart for two branches to drop one each without a conflict.
const D_LINES = [REASONED, 'f();', '', '', '', REASONED, 'g();', '', '', '', REASONED, 'h();'];
const without = line => D_LINES.filter((_, i) => i !== line).join('\n') + '\n';

function withD(fn) {
	withBaseline(repo => {
		repo.write('web/js/d.ts', D_LINES.join('\n') + '\n');
		repo.git('add', '-A');
		cs.runUpdate(repo.dir);
		repo.commitAll('d');
		fn(repo);
	});
}

// Branch "topic" off master, with one commit that leaves web/js/d.ts alone.
function unrelatedBranch(repo) {
	repo.git('checkout', '-q', '-b', 'topic');
	repo.write('web/js/clean.ts', 'export const x = 2;\n');
	repo.commitAll('unrelated');
}

// master holds d.ts with two directives against an entry of 3.
function withDrift(fn) {
	withD(repo => {
		repo.write('web/js/d.ts', without(0));
		repo.commitAll('drop without --update');
		fn(repo);
	});
}

test('A drop two merged changes left on the base passes a branch that leaves the file alone', () => {
	withD(repo => {
		for (const [branch, line] of [['t1', 0], ['t2', 5]]) {
			repo.git('checkout', '-q', '-b', branch, 'master');
			repo.write('web/js/d.ts', without(line));
			cs.runUpdate(repo.dir);
			repo.commitAll(branch);
		}
		repo.git('checkout', '-q', '-B', 'master', 't1');
		repo.git('cherry-pick', 't2');
		assert.match(repo.read(cs.BASELINE_REL), /"web\/js\/d\.ts": \{"eslint":2\}/);
		assert.equal(cs.countSuppressions('web/js/d.ts', repo.read('web/js/d.ts')).counts.eslint, 1);
		unrelatedBranch(repo);
		const res = cs.runCheck(repo.dir, 'master');
		assert.equal(res.ok, true, res.errors.join('\n'));
	});
});

test('A rise left on the base fails a branch that leaves the file alone', () => {
	withD(repo => {
		repo.write('web/js/d.ts', D_LINES.join('\n') + `\n${REASONED}\ni();\n`);
		repo.commitAll('rise without --update');
		unrelatedBranch(repo);
		assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/d\.ts: eslint 4 is above the baseline 3/);
	});
});

test('A drop in a file the branch changes fails without --update', () => {
	withD(repo => {
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('web/js/d.ts', without(0));
		repo.commitAll('drop');
		assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/d\.ts: eslint 2 is below the baseline 3/);
	});
});

test('An uncommitted drop fails against --base HEAD', () => {
	withD(repo => {
		repo.write('web/js/d.ts', without(0));
		assert.match(cs.runCheck(repo.dir, 'HEAD').errors.join('\n'), /web\/js\/d\.ts: eslint 2 is below the baseline 3/);
	});
});

test('Without --base a committed drop fails against master; an explicit base wins', () => {
	withD(repo => {
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('web/js/d.ts', without(0));
		repo.commitAll('drop');
		assert.match(cs.runCheck(repo.dir).errors.join('\n'), /web\/js\/d\.ts: eslint 2 is below the baseline 3/);
		const res = cs.runCheck(repo.dir, 'HEAD');
		assert.equal(res.ok, true, res.errors.join('\n'));
		assert.equal(res.note, undefined);
	});
});

test('Without --base and no branch to compare with, HEAD is the base and a note says so', () => {
	withBaseline(repo => {
		repo.git('branch', '-m', 'topic');
		const out = [];
		const silence = { error: console.error, log: console.log };
		console.error = console.log = line => out.push(line);
		try {
			for (const args of [[], ['--update']]) {
				out.length = 0;
				assert.equal(cs.main(['--root', repo.dir, ...args]), 0, out.join('\n'));
				assert.match(out.join('\n'), /HEAD is the base, so a committed drop/);
			}
			assert.equal(cs.main(['--root', repo.dir, '--base', 'no-such-rev']), 2);
		} finally {
			Object.assign(console, silence);
		}
	});
});

test('A drifted entry the branch edits is not excused', () => {
	withDrift(repo => {
		unrelatedBranch(repo);
		repo.write(cs.BASELINE_REL, repo.read(cs.BASELINE_REL).replace('"web/js/d.ts": {"eslint":3}', '"web/js/d.ts": {"eslint":4}'));
		const refused = () => assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/d\.ts: eslint 2 is below the baseline 4/);
		refused();
		repo.commitAll('edit the entry');
		refused();
	});
});

// Overwrites the given baseline entries, so that one can be stale or wrong.
function setEntries(repo, entries) {
	repo.write(cs.BASELINE_REL, cs.formatBaseline({ ...JSON.parse(repo.read(cs.BASELINE_REL)), ...entries }));
}

test('A drifted entry is not excused when the branch edits only its other key', () => {
	withDrift(repo => {
		unrelatedBranch(repo);
		setEntries(repo, { 'web/js/d.ts': { eslint: 3, checkstyle: 1 } });
		repo.commitAll('edit the other key');
		assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/d\.ts: eslint 2 is below the baseline 3/);
	});
});

test('A deleted file keeping its entry fails, before and after the deletion is committed', () => {
	withBaseline(repo => {
		repo.git('checkout', '-q', '-b', 'topic');
		repo.git('rm', '-q', 'src/b/B.java');
		const refused = () => assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /src\/b\/B\.java: checkstyle 0 is below the baseline 1/);
		refused();
		repo.commitAll('delete');
		refused();
	});
});

test('A rename excuses a drop on neither the old path nor the new one', () => {
	withBaseline(repo => {
		setEntries(repo, { 'src/b/C.java': { checkstyle: 2 } });
		repo.commitAll('stale entry');
		repo.git('checkout', '-q', '-b', 'topic');
		repo.git('mv', 'src/b/B.java', 'src/b/C.java');
		repo.commitAll('rename');
		const out = cs.runCheck(repo.dir, 'master').errors.join('\n');
		assert.match(out, /src\/b\/B\.java: checkstyle 0 is below the baseline 1/);
		assert.match(out, /src\/b\/C\.java: checkstyle 1 is below the baseline 2/);
	});
});

test('A file the branch adds on a path with a stale entry is not excused', () => {
	withBaseline(repo => {
		setEntries(repo, { 'web/js/z.ts': { eslint: 2 } });
		repo.commitAll('stale entry');
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('web/js/z.ts', `${REASONED}\nf();\n`);
		repo.commitAll('add');
		assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/z\.ts: eslint 1 is below the baseline 2/);
	});
});

// Counts depend on the scripts and the checkstyle.xml beside them, so this fixture runs its own copy.
// `edit` changes `rel` on a branch so that the untouched src/gen/A.java no longer counts.
function assertNoDropExcused(rel, edit) {
	const repo = initTempGitRepo();
	try {
		for (const script of ['check-suppressions.js', 'check-comments.js']) {
			repo.write(`scripts/${script}`, fs.readFileSync(new URL(script, import.meta.url), 'utf8'));
		}
		fs.symlinkSync(path.dirname(path.dirname(require.resolve('eslint/package.json'))), path.join(repo.dir, 'node_modules'));
		repo.write('.gitignore', 'node_modules\n');
		repo.write('config/checkstyle/checkstyle.xml', '<module name="MethodName"/>\n');
		repo.write('src/gen/A.java', '@SuppressWarnings("MethodName")\nclass A {}\n');
		const run = (...args) => spawnSync(process.execPath,
			[path.join(repo.dir, 'scripts/check-suppressions.js'), '--base', 'master', ...args], { encoding: 'utf8' });
		const passes = (...args) => {
			const res = run(...args);
			assert.equal(res.status, 0, res.stderr);
		};
		repo.commitAll('sources');
		passes('--update');
		repo.commitAll('baseline');
		repo.git('checkout', '-q', '-b', 'topic');
		passes();
		const before = repo.read(rel);
		const after = edit(before);
		assert.notEqual(after, before);
		repo.write(rel, after);
		const refused = () => assert.match(run().stderr, /src\/gen\/A\.java: checkstyle 0 is below the baseline 1/);
		refused();
		repo.commitAll('change the counting');
		refused();
		passes('--update');
		passes();
	} finally {
		repo.cleanup();
	}
}

test('A drop from a checkstyle.xml change is not excused in an untouched file', () => {
	assertNoDropExcused('config/checkstyle/checkstyle.xml', xml => xml.replace('MethodName', 'TypeName'));
});

test('A drop from a scanner change is not excused in an untouched file', () => {
	assertNoDropExcused('scripts/check-comments.js', js => js.replace('|codegen|', '|codegen|gen|'));
});

test('A base without a baseline file excuses no drop', () => {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		repo.git('checkout', '-q', '-b', 'topic');
		cs.runUpdate(repo.dir);
		setEntries(repo, { 'web/js/a.ts': { eslint: 3 } });
		repo.commitAll('first baseline');
		assert.match(cs.runCheck(repo.dir, 'master').errors.join('\n'), /web\/js\/a\.ts: eslint 2 is below the baseline 3/);
	} finally {
		repo.cleanup();
	}
});

test('An invalid baseline on the base fails, named as the base file', () => {
	withBaseline(repo => {
		const valid = repo.read(cs.BASELINE_REL);
		repo.write(cs.BASELINE_REL, '{\n');
		repo.commitAll('broken');
		repo.write(cs.BASELINE_REL, valid);
		assert.match(cs.runCheck(repo.dir, 'HEAD').errors.join('\n'), /^base [0-9a-f]{10}:config\/suppression-baseline\.json is not valid JSON/);
	});
});

test('A malformed or non-canonical baseline fails the check', () => {
	const repo = initTempGitRepo();
	try {
		seedRepo(repo);
		repo.write(cs.BASELINE_REL, '{"web/js/a.ts": {"eslint": "2"}}\n');
		assert.match(cs.runCheck(repo.dir).errors.join('\n'), /invalid count for "web\/js\/a\.ts" "eslint"/);
		cs.runUpdate(repo.dir);
		const canonical = repo.read(cs.BASELINE_REL);
		repo.write(cs.BASELINE_REL, JSON.stringify(JSON.parse(canonical), null, 2) + '\n');
		assert.match(cs.runCheck(repo.dir).errors.join('\n'), /not canonically formatted/);
	} finally {
		repo.cleanup();
	}
});

test('CLI main rejects unknown options and positional arguments', () => {
	const silence = { error: console.error };
	console.error = () => {};
	try {
		assert.equal(cs.main(['--bogus']), 2);
		assert.equal(cs.main(['extra']), 2);
		assert.equal(cs.main(['--root']), 2);
	} finally {
		console.error = silence.error;
	}
});
