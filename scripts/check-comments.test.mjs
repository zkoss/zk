/* check-comments.test.mjs

        Purpose:

        Description:

        History:
                Wed Dec 16 11:01:26 CST 2026, Created by peakerlee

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
const cc = require('./check-comments.js');

function initTempGitRepo() {
	const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-comments-'));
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
		commitAll(msg) {
			git('add', '-A');
			git('commit', '-m', msg);
		},
		cleanup() {
			fs.rmSync(dir, { recursive: true, force: true });
		},
	};
}

test('TS/JS lexer ignores regex literals, template text, and preserves JSDoc', () => {
	const src = [
		'#!/usr/bin/env node',
		'/* File header line 1. Copyright (C) 2026 Potix Corporation.',
		' * line 2',
		' * line 3',
		' */',
		"'use strict';",
		'/** @internal */',
		'export function parse(s) {',
		'  const r1 = /\\/\\/.*/g;',
		'  const r2 = /\\/\\* not a comment \\*\\//;',
		'  const t = `prefix /* not comment */ ${ /* ok */ s } // not comment`;',
		'  const q = 10 / 2 / 5;',
		'  return [r1, r2, t, q];',
		'}',
	].join('\n');
	const res = cc.analyzeFile('zk/src/main/resources/web/js/zk/sample.ts', src);
	assert.equal(res.thirdParty, false);
	assert.deepEqual(res.violations, []);
});

test('TS/JS lexer treats header after use strict and UTF-8 BOM as file header', () => {
	const src = [
		'\uFEFF\'use strict\';',
		'// Header line 1. Copyright (C) 2026 Potix Corporation.',
		'// Header line 2',
		'// Header line 3',
		'const x = 1;',
	].join('\n');
	const res = cc.analyzeFile('scripts/tool.js', src);
	assert.deepEqual(res.violations, []);
});

test('Java lexer handles text blocks, strings, and chars without false hits', () => {
	const src = [
		'/* Potix header. Copyright (C) 2026 Potix Corporation.',
		' * line 2',
		' * line 3',
		' */',
		'package org.zkoss.zk;',
		'public class Sample {',
		'  String s = "// not a comment";',
		'  char c = \'/\';',
		'  String block = """',
		'      // line 1 inside text block',
		'      // line 2 inside text block',
		'      // line 3 inside text block',
		'      /*package*/',
		'      escaped quotes: \\""" and ""\\"',
		'      // temp',
		'      """;',
		'  String trailing = """',
		'      // still inside text block',
		'      ends with quote \\"""";',
		'  // real single-line comment',
		'}',
	].join('\n');
	const res = cc.analyzeFile('zk/src/main/java/org/zkoss/zk/Sample.java', src);
	assert.deepEqual(res.violations, []);

	const onClosingLine = src.replace('      """;', '      """; // temp');
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/Sample.java', onClosingLine).counts, { R5: 1 });

	const onTrailingClose = src.replace('      ends with quote \\"""";', '      ends with quote \\""""; // temp');
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/Sample.java', onTrailingClose).counts, { R5: 1 });

	const withAfter = src + '\n// temp\n';
	const resAfter = cc.analyzeFile('zk/src/main/java/org/zkoss/zk/Sample.java', withAfter);
	assert.equal(resAfter.counts.R5, 1);
});

test('CSS lexer ignores strings and URLs and flags 3+ line block comments and dividers', () => {
	const src = [
		'/* File header. Copyright (C) 2026 Potix Corporation.',
		' * line 2',
		' * line 3',
		' */',
		'.a { background: url("https://example.com/*not-comment*/"); }',
		'/* 2-line ok',
		'   second line */',
		'/* 3-line block',
		'   line 2',
		'   line 3 */',
		'/* ─── Section banner ─── */',
		'/* */',
	].join('\n');
	const res = cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', src);
	assert.deepEqual(res.counts, { R1: 1, R2: 1, R4: 1 });
});

test('Rules R1-R7 catch violations while sparing valid comments and directives', () => {
	const src = [
		'/* Copyright (C) 2026 Potix Corporation. All Rights Reserved. */',
		'package org.zkoss.zktest.zats.test2;',
		'/** @author dev */',
		'public class B110_ZK_1Test {',
		'  // line 1',
		'  // line 2',
		'  // ZK-1234: line 3 still makes a 3-line run',
		'  int sep1 = 0;',
		'  //-- Object --//',
		'  int sep2 = 0;',
		'  //super//',
		'  int sep3 = 0;',
		'  // --------',
		'  /*package*/ void f() {',
		'    /** */',
		'    /* */',
		'    //',
		'    int s1 = 0;',
		'    // temp',
		'    int s2 = 0;',
		'    // System.out.println(x);',
		'    int s3 = 0;',
		'    // value = value.trim();',
		'    int s4 = 0;',
		'    // keep line 1',
		'    // keep line 2',
		'    // eslint-disable-next-line no-unused-vars',
		'    int a = 1; // trailing 1',
		'    int b = 2; // trailing 2',
		'    int c = 3; // trailing 3',
		'    /*safe*/',
		'    // debug-js',
		'    // Test for ZK-3762',
		'  }',
		'}',
	].join('\n');
	const res = cc.analyzeFile('zktest/src/test/java/org/zkoss/zktest/zats/test2/B110_ZK_1Test.java', src);
	assert.deepEqual(res.counts, { R1: 1, R2: 3, R3: 1, R4: 3, R5: 2, R6: 1, R7: 1 });
});

test('R7 applies to a test2 test under src/test/java, zats or webdriver, not to a main-source path', () => {
	const src = ['package a;', '', '/**', ' * @author x', ' */', 'public class SubmitTest {', '}'].join('\n');
	const counts = p => cc.analyzeFile(p, src).counts;
	assert.deepEqual(counts('zephyr-test/src/test/java/org/zkoss/zephyr/webdriver/test2/B65_ZK_1746Test.java'), { R7: 1 });
	assert.deepEqual(counts('zktest/src/test/java/org/zkoss/zktest/zats/test2/B1Test.java'), { R7: 1 });
	assert.deepEqual(counts('zktest/src/main/java/org/zkoss/zktest/test2/SubmitTest.java'), {});
});

test('Directives do not match English words like safe or global in prose', () => {
	const src = [
		'const x = 1;',
		'/* It is safe to mutate the global state here',
		' * because callers serialize access',
		' * across ticks. */',
	].join('\n');
	const res = cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', src);
	assert.deepEqual(res.counts, { R1: 1 });
});

test('R6 narrowed heuristic catches commented-out code and rejects English prose ending in ;', () => {
	const codeLines = [
		'value = value.trim();',
		'this._foo = bar;',
		'Verifier.checkElementName(elementName, getLocator());',
		'if (inSelectMold()) {',
		'} else if (age < 18) {',
		'return ((Exception) ex).getCause();',
		'throw new IllegalArgumentException("bad");',
		'const x = foo.bar();',
		'int count = list.size();',
		'setTimeout(function() {',
		'})();',
		'delete wgt._isDragging;',
		'i++;',
	];
	for (const line of codeLines) {
		assert.equal(cc.isCommentedOutCode(line), true, `expected R6 hit: ${line}`);
	}

	const proseLines = [
		"The default 'date range' label moved to the EE za11y tier (msgza11y);",
		'getMessage() must be populated (the localized DATE_REQUIRED reason);',
		'1. the Grid and Listbox constants must be equal;',
		'verbatim (an AST walk would re-serialise them, losing the authored spelling);',
		'ZK-6055: in dynamic mode need add unsafe-hashes and whitelist for javascript:void(0);',
		'ignore for new URL();',
		'see the comment inside applyChangesToContent();',
		'return -1, not found;',
		'input -> exports.x = x;',
	];
	for (const line of proseLines) {
		assert.equal(cc.isCommentedOutCode(line), false, `expected prose (not R6): ${line}`);
	}
});

test('Third-party detection checks file header only, not body prose mentioning copied', () => {
	const vendor = '/* Copyright (c) 2020 External Author, MIT License */\nconst x = 1;\n// temp\n';
	assert.equal(cc.analyzeFile('zk/a.js', vendor).thirdParty, true);

	const potix = [
		'/* Copyright (C) 2026 Potix Corporation. All Rights Reserved. */',
		'package org.zkoss.zul;',
		'/** If false, the content of the specified list is copied. */',
		'public class ListModelList {',
		'  // temp',
		'}',
	].join('\n');
	const res = cc.analyzeFile('zul/src/main/java/org/zkoss/zul/ListModelList.java', potix);
	assert.equal(res.thirdParty, false);
	assert.deepEqual(res.counts, { R5: 1 });
});

test('parseBaselineFile validates schema, top-level keys, exempt entries, and baseline counts', () => {
	const good = JSON.stringify({
		exempt: {
			'zktest/src/main/webapp/js/d3.js': 'third-party: D3.js',
			'zel/src/main/java/org/zkoss/zel/impl/parser/ELParser.java': 'generated: JJTree/JavaCC',
		},
		baseline: {
			'a/File.ts': { R2: 2 },
			'b/File.java': { R1: 0, R4: 1 },
		},
	});
	const parsed = cc.parseBaselineFile(good, cc.BASELINE_REL);
	assert.equal(parsed.okJson, true);
	assert.deepEqual(parsed.errors, []);
	assert.deepEqual(parsed.exempt, {
		'zktest/src/main/webapp/js/d3.js': 'third-party: D3.js',
		'zel/src/main/java/org/zkoss/zel/impl/parser/ELParser.java': 'generated: JJTree/JavaCC',
	});
	assert.deepEqual(parsed.baseline, {
		'a/File.ts': { R2: 2 },
		'b/File.java': { R1: 0, R4: 1 },
	});

	for (const raw of ['{bad json', '[]', 'null', '42']) {
		const res = cc.parseBaselineFile(raw, cc.BASELINE_REL);
		assert.equal(res.okJson, false, raw);
		assert.deepEqual(res.exempt, {});
		assert.deepEqual(res.baseline, {});
		assert.equal(res.errors.length, 1);
	}

	const unknownKey = cc.parseBaselineFile(JSON.stringify({ exempt: {}, baseline: {}, extra: {} }), cc.BASELINE_REL);
	assert.equal(unknownKey.okJson, true);
	assert.match(unknownKey.errors.join('\n'), /unknown top-level key "extra"/);

	const badExempt = cc.parseBaselineFile(JSON.stringify({
		exempt: {
			'': 'third-party: Lib',
			' lead/Space.js': 'third-party: Lib',
			'trail/Space.js ': 'third-party: Lib',
			'foo/Bar.java': 'legacy: old code',
			'foo/Baz.java': 'third-party:   ',
			'foo/Trim.java': ' third-party: Lib',
			'foo/Trail.java': 'third-party: Lib ',
			'foo/Num.java': 123,
			'good/Lib.js': 'third-party: ValidLib',
		},
		baseline: {},
	}), cc.BASELINE_REL);
	assert.equal(badExempt.okJson, true);
	assert.equal(badExempt.errors.length, 8);
	assert.deepEqual(badExempt.exempt, { 'good/Lib.js': 'third-party: ValidLib' });

	const badBaseline = cc.parseBaselineFile(JSON.stringify({
		exempt: {},
		baseline: {
			'bad/Array.java': [],
			'bad/Rule.java': { R9: 1 },
			'bad/Neg.java': { R1: -1 },
			'bad/Float.java': { R1: 1.5 },
			'bad/Str.java': { R1: '1' },
			'good/Ok.java': { R5: 2 },
		},
	}), cc.BASELINE_REL);
	assert.equal(badBaseline.okJson, true);
	assert.equal(badBaseline.errors.length, 5);
	assert.deepEqual(badBaseline.baseline, { 'good/Ok.java': { R5: 2 } });

	const badSections = cc.parseBaselineFile(JSON.stringify({ exempt: [], baseline: null }), cc.BASELINE_REL);
	assert.equal(badSections.okJson, true);
	assert.equal(badSections.errors.length, 2);
});

test('formatBaseline emits canonical merged JSON and drops empty baseline entries', () => {
	const out = cc.formatBaseline(
		{
			'b/File.java': { R4: 1, R1: 3, R2: 0 },
			'c/Empty.java': {},
			'd/Zero.java': { R5: 0 },
			'a/File.ts': { R2: 2 },
		},
		{
			'path/to/vendor.js': 'third-party: <library>',
			'path/to/file': 'generated: <tool>',
		}
	);
	assert.equal(out, [
		'{',
		'  "exempt": {',
		'    "path/to/file": "generated: <tool>",',
		'    "path/to/vendor.js": "third-party: <library>"',
		'  },',
		'  "baseline": {',
		'    "a/File.ts": {"R2":2},',
		'    "b/File.java": {"R1":3,"R4":1}',
		'  }',
		'}',
		'',
	].join('\n'));
	assert.equal(cc.formatBaseline({}), '{\n  "exempt": {},\n  "baseline": {}\n}\n');
});

test('runUpdate preserves exempt and refuses to overwrite on invalid JSON, unknown keys, or invalid exempt', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/A.java', 'public class A {\n  // temp\n}\n');
		repo.write('vendor/d3.js', 'var x = 1;\n// temp\n');
		repo.commitAll('initial');

		const bp = path.join(repo.dir, cc.BASELINE_REL);
		repo.write(cc.BASELINE_REL, JSON.stringify({ exempt: { 'vendor/d3.js': 'third-party: D3.js' } }));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const updated = JSON.parse(fs.readFileSync(bp, 'utf8'));
		assert.deepEqual(updated.exempt, { 'vendor/d3.js': 'third-party: D3.js' });
		assert.deepEqual(updated.baseline, { 'src/A.java': { R5: 1 } });

		for (const bad of [
			'{not json',
			'{"src/A.java":{"R5":1}}\n',
			'{"exempt":{"vendor/d3.js":"legacy: bad"},"baseline":{}}\n',
			'{"exempt":[],"baseline":{}}\n',
		]) {
			repo.write(cc.BASELINE_REL, bad);
			const res = cc.runUpdate(repo.dir);
			assert.equal(res.ok, false, bad);
			assert.equal(fs.readFileSync(bp, 'utf8'), bad, `must not overwrite: ${bad}`);
		}
	} finally {
		repo.cleanup();
	}
});

test('Ratchet end-to-end: bootstrap, Check A, Check B, renames, allowlist base enforcement, staleness', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/Existing.java', 'public class Existing {\n  // temp\n  // a = 1;\n}\n');
		repo.write('src/Clean.java', 'public class Clean {\n  int x = 1;\n}\n');
		repo.write('vendor/d3.js', 'var x = 1;\n// temp\n');
		repo.write('vendor/mit.js', '/* MIT License */\nvar y = 1;\n// temp\n');
		repo.commitAll('initial');

		// 1. Bootstrap PR: no baseline on master yet
		repo.git('checkout', '-b', 'bootstrap');
		writeBaseline(repo, {}, { 'vendor/d3.js': 'third-party: D3.js' });
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const bootRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(bootRes.ok, true, bootRes.errors.join('\n'));
		assert.equal(bootRes.isBootstrap, true);
		repo.commitAll('add comment ratchet');
		repo.git('checkout', 'master');
		repo.git('merge', '--ff-only', 'bootstrap');

		// 2. Check A: PR adds a new violation and tries to bless it with --update -> must FAIL
		repo.git('checkout', '-b', 'pr-add-violation', 'master');
		repo.write('src/Clean.java', 'public class Clean {\n  // temp\n  int x = 1;\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const addRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(addRes.ok, false);
		assert.match(addRes.errors.join('\n'), /src\/Clean\.java: R5 .* increased from 0 to 1/);

		// 3. Base-branch allowlist anti-bypass: PR tries to exempt its own new violation -> must FAIL Check A
		setExempt(repo, { 'vendor/d3.js': 'third-party: D3.js', 'src/Clean.java': 'third-party: Fake' });
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const bypassRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(bypassRes.ok, false);
		assert.match(bypassRes.errors.join('\n'), /src\/Clean\.java: R5 .* increased from 0 to 1/);

		// 4. Check B: PR reduces violations without --update -> FAILS; after --update -> PASSES
		repo.git('checkout', '--', '.');
		repo.git('checkout', '-b', 'pr-reduce', 'master');
		repo.write('src/Existing.java', 'public class Existing {\n  // a = 1;\n}\n');
		const unupdatedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(unupdatedRes.ok, false);
		assert.match(unupdatedRes.errors.join('\n'), /src\/Existing\.java R5 baseline=1 actual=0/);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const reducedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(reducedRes.ok, true, reducedRes.errors.join('\n'));
		// Non-canonical JSON formatting fails Check B
		const bp = path.join(repo.dir, 'config/comment-baseline.json');
		fs.writeFileSync(bp, JSON.stringify(JSON.parse(fs.readFileSync(bp, 'utf8')), undefined, 4) + '\n');
		const fmtRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(fmtRes.ok, false);
		assert.match(fmtRes.errors.join('\n'), /not canonically formatted/);

		// 5. Rename carry-over: both staged and committed git mv preserve counts
		repo.git('checkout', '--', '.');
		repo.git('checkout', '-b', 'pr-rename', 'master');
		repo.git('mv', 'src/Existing.java', 'src/Renamed.java');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const stagedRenameRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(stagedRenameRes.ok, true, stagedRenameRes.errors.join('\n'));
		repo.commitAll('rename file');
		const committedRenameRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(committedRenameRes.ok, true, committedRenameRes.errors.join('\n'));
		// Adding a new violation on the renamed file still fails Check A
		repo.write('src/Renamed.java', 'public class Existing {\n  // temp\n  // test\n  // a = 1;\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const renameIncreaseRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(renameIncreaseRes.ok, false);
		assert.match(renameIncreaseRes.errors.join('\n'), /src\/Renamed\.java \(renamed from src\/Existing\.java\): R5 .* increased from 1 to 2/);

		// 6. Stale exemption fails when exempt file is cleaned or deleted; an entry on a licensed file is harmless
		repo.git('checkout', '--', '.');
		repo.git('checkout', '-b', 'pr-stale', 'master');
		repo.write('vendor/d3.js', 'var x = 1;\n');
		const staleRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(staleRes.ok, false);
		assert.match(staleRes.errors.join('\n'), /stale exemption "vendor\/d3\.js"/);
		setExempt(repo, { 'vendor/mit.js': 'third-party: MitLib' });
		const licensedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(licensedRes.ok, true, licensedRes.errors.join('\n'));
		assert.deepEqual(licensedRes.warnings, []);
		setExempt(repo, {});
		const cleanedExemptRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(cleanedExemptRes.ok, true, cleanedExemptRes.errors.join('\n'));

		// 7. Old-base anti-bypass: branch forked before baseline existed still enforces master tip
		repo.git('checkout', '--', '.');
		repo.git('checkout', '-b', 'pr-old-base', 'master~1');
		repo.write('src/BrandNew.java', 'public class BrandNew {\n  // temp\n}\n');
		repo.git('add', 'src/BrandNew.java');
		writeBaseline(repo, {}, { 'vendor/d3.js': 'third-party: D3.js' });
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const oldBaseRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(oldBaseRes.ok, false);
		assert.equal(oldBaseRes.isBootstrap, false);
		assert.match(oldBaseRes.errors.join('\n'), /src\/BrandNew\.java: R5 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Untracked files are not scanned; staged ones are', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/A.java', 'public class A {\n  int x = 1;\n}\n');
		repo.commitAll('initial');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('add baseline');

		repo.write('scratch/Notes.java', 'public class Notes {\n  // line 1\n  // line 2\n  // line 3\n}\n');
		const untrackedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(untrackedRes.ok, true, untrackedRes.errors.join('\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		assert.equal(fs.readFileSync(path.join(repo.dir, cc.BASELINE_REL), 'utf8'), '{\n  "exempt": {},\n  "baseline": {}\n}\n');

		repo.git('add', 'scratch/Notes.java');
		const stagedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(stagedRes.ok, false);
		assert.match(stagedRes.errors.join('\n'), /scratch\/Notes\.java: R1 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('CLI main rejects unknown options, positional arguments, and a bad --base', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/A.java', 'public class A {\n  int x = 1;\n}\n');
		repo.commitAll('init');
		assert.equal(cc.main(['--bogus-flag']), 2);
		assert.equal(cc.main([path.join(repo.dir, 'src/A.java')]), 2);
		assert.equal(cc.main(['--base']), 2);
		assert.equal(cc.main(['--root', repo.dir, '--base', 'no-such-branch']), 2);
	} finally {
		repo.cleanup();
	}
});

test('Only the first comment before code is the header; later pre-code comments are counted', () => {
	const java = [
		'/* Copyright (C) 2026 Potix Corporation. All Rights Reserved. */',
		'// line 1',
		'// line 2',
		'// line 3',
		'/* ─── Section ─── */',
		'// foo.bar();',
		'package org.zkoss.zul;',
		'public class A {}',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zul/src/main/java/org/zkoss/zul/A.java', java).counts, { R1: 1, R2: 1, R6: 1 });

	const ts = [
		'// header line 1. Copyright (C) 2026 Potix Corporation.',
		'// header line 2',
		'',
		'// line 1',
		'// line 2',
		'// line 3',
		'/* ─── Section ─── */',
		'// foo.bar();',
		'export const x = 1;',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts).counts, { R1: 1, R2: 1, R6: 1 });

	const css = [
		'/* File header. Copyright (C) 2026 Potix Corporation.',
		' * line 2',
		' * line 3',
		' */',
		'/* ─── Section ─── */',
		'/* 3-line block',
		'   line 2',
		'   line 3 */',
		'.a { color: red; }',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', css).counts, { R1: 1, R2: 1 });
});

test('A lint directive above the header does not take its place', () => {
	const ts = [
		'// eslint-disable-next-line @typescript-eslint/ban-ts-comment',
		'// @ts-nocheck',
		'/* eslint-disable @typescript-eslint/dot-notation */',
		'/* a.ts',
		'',
		'Copyright (C) 2026 Potix Corporation. All Rights Reserved.',
		'*/',
		'// line 1',
		'// line 2',
		'// line 3',
		'export const x = 1;',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts).counts, { R1: 1 });
});

test('Third-party detection still reads a licence in a later comment before code', () => {
	const js = '/* Potix wrapper header */\n/* Copyright (c) 2020 External Author, MIT License */\nvar x = 1;\n// temp\n';
	assert.equal(cc.analyzeFile('zk/a.js', js).thirdParty, true);
	const java = '/* Potix wrapper header */\n// Licensed under the Apache License, Version 2.0\npackage a;\nclass A {}\n';
	assert.equal(cc.analyzeFile('a/A.java', java).thirdParty, true);
});

function initRatchetRepo(files) {
	const repo = initTempGitRepo();
	for (const [rel, content] of Object.entries(files)) repo.write(rel, content);
	repo.git('add', '-A');
	assert.equal(cc.runUpdate(repo.dir).ok, true);
	repo.commitAll('initial with baseline');
	return repo;
}

function branch(repo, name) {
	repo.git('checkout', '-q', '-f', '-B', name, 'master');
}

function readBaselineFile(repo) {
	return JSON.parse(fs.readFileSync(path.join(repo.dir, cc.BASELINE_REL), 'utf8'));
}

function readBaseline(repo) {
	return readBaselineFile(repo).baseline;
}

function writeBaseline(repo, counts, exempt = {}) {
	const full = path.join(repo.dir, cc.BASELINE_REL);
	fs.mkdirSync(path.dirname(full), { recursive: true });
	fs.writeFileSync(full, cc.formatBaseline(counts, exempt));
}

function setExempt(repo, exempt) {
	const full = path.join(repo.dir, cc.BASELINE_REL);
	const counts = fs.existsSync(full) ? readBaseline(repo) : {};
	writeBaseline(repo, counts, exempt);
}

const OTHER = 'public class Other {\n  int x = 1;\n}\n';
const X2 = 'public class X {\n  // temp\n  int a = 1;\n  // test\n}\n';
const X1 = 'public class X {\n  // temp\n  int a = 1;\n}\n';
const RUN = '  // line 1\n  // line 2\n  // line 3\n';

test('Ratchet: an untouched R1 run whose lines are all empty bodies is not new when another line of the file changes', () => {
	const base = 'public class E {\n  // ...\n  // ...\n  // ...\n  int a = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/E.java': base });
	try {
		assert.equal(readBaseline(repo)['src/E.java'].R1, 1);
		branch(repo, 'pr-edit-code');
		repo.write('src/E.java', base.replace('int a = 1', 'int a = 2'));
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, true, res.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a surplus baseline entry left on the base does not fail a PR that leaves the file alone', () => {
	const repo = initRatchetRepo({ 'src/X.java': X2, 'src/Other.java': OTHER });
	try {
		assert.deepEqual(readBaseline(repo)['src/X.java'], { R5: 2 });
		repo.write('src/X.java', X1);
		repo.commitAll('drop one R5 from X without --update');

		branch(repo, 'pr-other');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		const otherRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(otherRes.ok, true, otherRes.errors.join('\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const otherUpdatedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(otherUpdatedRes.ok, true, otherUpdatedRes.errors.join('\n'));

		branch(repo, 'pr-readd');
		repo.write('src/X.java', X2);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const readdRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(readdRes.ok, false);
		assert.match(readdRes.errors.join('\n'), /src\/X\.java: R5 .* increased from 1 to 2/);

		branch(repo, 'pr-edit-x');
		repo.write('src/X.java', X1.replace('1', '2'));
		const editRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(editRes.ok, false);
		assert.match(editRes.errors.join('\n'), /src\/X\.java R5 baseline=2 actual=1/);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const editUpdatedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(editUpdatedRes.ok, true, editUpdatedRes.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a violation the base baseline lacks does not fail a PR, and its ceiling is the base file', () => {
	const repo = initRatchetRepo({ 'src/Z.java': 'public class Z {\n  int a = 1;\n}\n', 'src/Other.java': OTHER });
	try {
		const z1 = 'public class Z {\n' + RUN + '  int a = 1;\n}\n';
		repo.write('src/Z.java', z1);
		repo.commitAll('add an R1 to Z without --update');

		branch(repo, 'pr-other');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		const otherRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(otherRes.ok, true, otherRes.errors.join('\n'));

		branch(repo, 'pr-edit-z');
		repo.write('src/Z.java', z1.replace('1;', '2;'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const editRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(editRes.ok, true, editRes.errors.join('\n'));

		branch(repo, 'pr-add-z');
		repo.write('src/Z.java', z1.replace('}\n', RUN + '}\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const addRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(addRes.ok, false);
		assert.match(addRes.errors.join('\n'), /src\/Z\.java: R1 .* increased from 1 to 2/);
		assert.equal(addRes.errors.length, 2, 'the header and the new run only');
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: an untouched file\'s entry must equal the base entry or the actual count', () => {
	const repo = initRatchetRepo({ 'src/X.java': X1, 'src/Other.java': OTHER });
	try {
		branch(repo, 'pr-tamper');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		writeBaseline(repo, { 'src/X.java': { R5: 5 } });
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/X\.java R5 baseline=5 actual=1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a deleted file\'s entry must go', () => {
	const repo = initRatchetRepo({ 'src/X.java': X1, 'src/Other.java': OTHER });
	try {
		branch(repo, 'pr-delete');
		repo.git('rm', '-q', 'src/X.java');
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/X\.java R5 baseline=1 actual=0/);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const updatedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(updatedRes.ok, true, updatedRes.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a new file is counted even with a licence header; a file third-party at the base is not', () => {
	const vendor = '/* Copyright (c) 2020 External Author, MIT License */\nvar x = 1;\n// temp\n';
	const repo = initRatchetRepo({ 'vendor/old.js': vendor });
	try {
		branch(repo, 'pr-vendor');
		repo.write('vendor/new.js', vendor.replace('MIT License', 'MIT License. Adapted from lib.js'));
		repo.git('add', 'vendor/new.js');
		repo.write('vendor/old.js', vendor + 'var y = 1;\n// temp\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		const out = res.errors.join('\n');
		assert.match(out, /vendor\/new\.js: R5 .* increased from 0 to 1/);
		assert.doesNotMatch(out, /vendor\/old\.js/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a licence phrase added to an own-code file does not hide its new violations', () => {
	const own = '/* B.java\n\nCopyright (C) 2026 Potix Corporation. All Rights Reserved.\n*/\npublic class B {\n  // temp\n  int a = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/B.java': own });
	try {
		branch(repo, 'pr-licence');
		repo.write('src/B.java', own.replace('Copyright', 'Adapted from Button.ts.\nCopyright')
			.replace('  int a = 1;\n', '  int a = 1;\n  // temp\n  int b = 1;\n  // temp\n'));
		assert.equal(cc.analyzeFile('src/B.java', fs.readFileSync(path.join(repo.dir, 'src/B.java'), 'utf8')).thirdParty, true);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/B\.java: R5 .* increased from 1 to 3/);
	} finally {
		repo.cleanup();
	}
});

test('The safe directive matches only its exact form', () => {
	const src = [
		'const x = 1;',
		'/* Safety: callers hold the lock',
		'   so the cache cannot change',
		'   under us */',
		'const y = 1;',
		'/* Global state: one per desktop',
		'   shared by every widget',
		'   until unbind */',
		'const z = 1;',
		'/*safe*/',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', src).counts, { R1: 2 });
});

test('R6 checks every line of block comments', () => {
	const src = 'const x = 1;\n/* this.doThing(a); */\nconst y = 1;\n/* keep it simple */\nconst z = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', src).counts, { R6: 1 });
	const audio = [
		'export function play(wgt, n, fn) {',
		'\ttry {',
		'\t\tvoid n[fn]();',
		'\t} catch (e) {',
		'\t\tconst x = 1;',
		'\t\t/* if (!wgt._isUnbinded)',
		'\t\t\tjq.alert(msgzul.NO_AUDIO_SUPPORT + \'\\n\' + e.message); */',
		'\t\tzk.debugLog(e.message);',
		'\t}',
		'}',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/med/Audio.ts', audio).counts, { R6: 1 });
});

test('R2 catches #, *, ~ and _ dividers, --X-- without trailing //, a bare super label and #region folds', () => {
	const markers = ['// #####', '// ***** X *****', '// ~~~~~', '// __________', '/* ##### */', '//-- Object --', '// super', '// #region helpers', '// #endregion'];
	const src = ['public class A {'];
	for (const m of markers) src.push('  ' + m, '  int f' + src.length + ' = 0;');
	src.push('}');
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', src.join('\n')).counts, { R2: markers.length });
});

test('R2 counts a double-line ═ divider and ═══ Heading ═══ like ─, in TS and CSS', () => {
	const ts = c => ['export class A {', '  ' + c, '  x = 1;', '}'].join('\n');
	for (const c of ['// ════════════', '// ═══ Radiogroup ═══', '/* ═══ Radiogroup ═══ */']) {
		assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts(c)).counts, { R2: 1 }, c);
	}
	for (const c of ['/* ═══ Radiogroup ═══ */', '/* ════════ */']) {
		const css = c + '\n.z-a {\n  color: red;\n}';
		assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', css).counts, { R2: 1 }, c);
	}
});

test('R3 catches /*package-private*/ and /**package*/ variants', () => {
	const src = [
		'public class A {',
		'  /*package-private*/ void f() {}',
		'  /**package*/ void g() {}',
		'  /**package-private*/ void h() {}',
		'  /** package private */ void i() {}',
		'  /**pkg*/ void j() {}',
		'  /**Package*/ void k() {}',
		'}',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', src).counts, { R3: 6 });
	const ts = 'export class A {\n\t/**package-private*/ m() {}\n\t/**pkg*/ n() {}\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts).counts, { R3: 2 });
});

test('R4 treats .,;:!? or zero-width only bodies as empty; a lone closing bracket is R6', () => {
	const src = 'const a = 1;\n// .\nconst b = 1;\n// \u200B\nconst c = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', src).counts, { R4: 2 });
	const brackets = 'const a = 1;\n//}\nconst b = 1;\n// },\nconst c = 1;\n// });\nconst d = 1;\n//@};\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', brackets).counts, { R6: 4 });
	const paths = 'public class A {\n  void f() {\n    sb.delete(0, 2); // "./" -> ""\n    int a = 1;\n    // "/" => ""\n  }\n}\n';
	assert.deepEqual(cc.analyzeFile('zcommon/src/main/java/org/zkoss/io/Files.java', paths).counts, {});
});

test('R5 skips prose that merely starts with a debug call, keeps the call statement', () => {
	const ts = 'const a = 1;\n// alert() would block the UI thread, so use zk.alert\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts).counts, {});
	const java = 'class A {\n\t// e.printStackTrace() is not enough here: the caller logs it\n\tint a;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/A.java', java).counts, {});
	const calls = 'const a = 1;\n// console.log(a, b)\nconst b = 1;\n// zk.log(\'x\');\nconst c = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', calls).counts, { R5: 2 });
	const sysout = 'class A {\n\t// System.out.println(x);\n\tint a;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/A.java', sysout).counts, { R5: 1 });
});

test('R5 catches zk.log, window.console and console[...] leftovers', () => {
	const src = 'const a = 1;\n// zk.log(x);\nconst b = 1;\n// window.console.log(x);\nconst c = 1;\n// console[\'log\'](x);\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', src).counts, { R5: 3 });
});

test('R5 keeps TODO remove, a Never-delete TODO, and still catches temp', () => {
	const body = (c) => 'public class A {\n\tvoid f() {\n\t\tint a = 1;\n\t\t' + c + '\n\t\tint b = 2;\n\t}\n}\n';
	for (const c of ['// TODO remove', '/* TODO remove */', '// todo remove.']) {
		assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/A.java', body(c)).counts, {}, c);
	}
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/org/zkoss/zk/A.java', body('// temp')).counts, { R5: 1 });
});

test('.mjs, .cjs and .d.ts files are scanned', () => {
	assert.deepEqual(cc.analyzeFile('zk/a.d.ts', 'declare const x: number;\n// temp\nexport {};\n').counts, { R5: 1 });
	assert.deepEqual(cc.analyzeFile('scripts/a.mjs', 'import x from \'y\';\n// temp\nexport default x;\n').counts, { R5: 1 });
	const repo = initRatchetRepo({
		'scripts/a.mjs': 'export const a = 1;\n// temp\n',
		'scripts/b.cjs': 'module.exports = 1;\n// temp\n',
		'types/c.d.ts': 'declare const c: number;\n// temp\n',
	});
	try {
		assert.deepEqual(Object.keys(readBaseline(repo)), ['scripts/a.mjs', 'scripts/b.cjs', 'types/c.d.ts']);
	} finally {
		repo.cleanup();
	}
});

test('A noinspection directive followed by prose is an ordinary comment', () => {
	const directive = 'const a = 1;\n// line 1\n// noinspection JSUnusedGlobalSymbols\n// line 3\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', directive).counts, {});
	const prose = 'const a = 1;\n// line 1\n// noinspection JSUnusedGlobalSymbols because the caller checks it\n// line 3\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', prose).counts, { R1: 1 });
});

test('A TS/JS /** not attached to a declaration is an ordinary block comment', () => {
	const src = [
		'export function f(): void {',
		'\tconst a = 1;',
		'\t/** line 1',
		'\t * line 2',
		'\t * line 3 */',
		'}',
		'/** attached',
		' * doc',
		' * comment */',
		'export function g(): void {}',
		'void f();',
		'/** this.doThing(a); */',
	].join('\n');
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', src).counts, { R1: 1, R6: 1 });
	const java = 'public class A {\n  void f() {\n    int a = 1;\n    /** line 1\n     * line 2\n     * line 3 */\n  }\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', java).counts, { R1: 1 });
});

test('A Java /** is doc at type-body level, an ordinary comment inside a method, initializer or lambda body', () => {
	const doc3 = '/** line 1\n * line 2\n * line 3 */\n';
	const kept = doc3 + 'package a;\n' + doc3 + '@Deprecated\npublic class A<T> extends B implements C {\n'
		+ doc3 + '\tprivate int x = f("{");\n' + doc3 + '\tpublic A(int a) { super(a); }\n'
		+ doc3 + '\tvoid m(Record record) {}\n' + doc3 + '\tstatic class N {\n' + doc3 + '\t\tvoid n() {}\n\t}\n'
		+ doc3 + '\tinterface I {\n' + doc3 + '\t\tvoid i();\n\t}\n' + doc3 + '\t@interface Ann {\n' + doc3 + '\t\tString value();\n\t}\n'
		+ doc3 + '\trecord R(int a) {\n' + doc3 + '\t\tR {}\n\t}\n'
		+ doc3 + '\tenum E {\n' + doc3 + '\t\tX(g(1)) {\n' + doc3 + '\t\t\tvoid e() {}\n\t\t},\n' + doc3 + '\t\tY {\n' + doc3 + '\t\t\tvoid e() {}\n\t\t};\n'
		+ doc3 + '\t\tvoid e() {}\n\t}\n'
		+ doc3 + '\tRunnable r = new Runnable() {\n' + doc3 + '\t\tpublic void run() {}\n\t};\n'
		+ doc3 + '\tObject o = new java.util.ArrayList<String>(g(1)) {\n' + doc3 + '\t\tint size;\n\t};\n'
		+ '}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/a/A.java', kept).counts, {});

	const counted = 'public class A {\n\tvoid f() {\n' + doc3 + '\t\tg();\n\t\tif (h(new int[] {1})) {\n' + doc3 + '\t\t\tg();\n\t\t}\n'
		+ '\t\tRunnable r = () -> {\n' + doc3 + '\t\t\tg();\n\t\t};\n\t\t/** System.out.println(x); */\n\t\tg();\n\t}\n'
		+ '\tstatic {\n' + doc3 + '\t\tg();\n\t}\n\t{\n' + doc3 + '\t\tg();\n\t}\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/a/A.java', counted).counts, { R1: 5, R5: 1 });
});

test('R1 runs include own-line block comments, counted once', () => {
	const mixed = 'const a = 1;\n/* line 1\n   line 2 */\n// line 3\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', mixed).counts, { R1: 1 });
	const inside = 'const a = 1;\n// a\n/* b\n   c\n   d */\n// e\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', inside).counts, { R1: 1 });
	const labels = '/* a */ .x { color: red; }\n/* b */ .y { color: red; }\n/* c */ .z { color: red; }\n';
	assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', labels).counts, {});
});

test('R6 no longer spares => arrows; -> stays prose', () => {
	assert.equal(cc.isCommentedOutCode('items.forEach(x => x.close());'), true);
	assert.equal(cc.isCommentedOutCode('input -> exports.x = x;'), false);
});

test('Ratchet: swapping one violation for another at the same count fails; moving one passes', () => {
	const t = 'public class T {\n  // temp\n  int a = 1;\n  int b = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/T.java': t });
	try {
		branch(repo, 'pr-swap');
		repo.write('src/T.java', t.replace('// temp', '// test'));
		const swapRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(swapRes.ok, false);
		assert.match(swapRes.errors.join('\n'), /src\/T\.java: R5 .*new violation not in the base/);
		assert.match(swapRes.errors.join('\n'), /src\/T\.java:2: \[R5\] \/\/ test/);

		branch(repo, 'pr-move');
		repo.write('src/T.java', 'public class T {\n  int a = 1;\n    //   temp\n  int b = 1;\n}\n');
		const moveRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(moveRes.ok, true, moveRes.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: an R1 run matches the base run it shares a line with', () => {
	const keys = 'public class K {\n  int a = 1;\n\n  // ===== Keys whose rendered value is resolved server-side =====\n'
		+ '  // renderProperties ships getRealFormat(), while the\n  // Updater ships the raw attribute.\n\n  int b = 1;\n}\n';
	const grid = 'export default {};\n\n// ── Responsive breakpoint defaults ────────\n// `xs` is implicit (< sm) and has no token form\n'
		+ '// cascade-down from the smallest defined token.\n// See the spec.\nexport const x = 1;\n';
	const repo = initRatchetRepo({ 'src/K.java': keys, 'src/grid.ts': grid });
	try {
		branch(repo, 'pr-edit-first');
		repo.write('src/K.java', keys.replace('// ===== Keys whose rendered value is resolved server-side =====', '// Keys whose rendered value is resolved server-side'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const editRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });

		branch(repo, 'pr-drop-first');
		repo.write('src/grid.ts', grid.replace('// ── Responsive breakpoint defaults ────────\n', ''));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const dropRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.deepEqual([editRes.errors, dropRes.errors], [[], []]);

		branch(repo, 'pr-replace-run');
		repo.write('src/K.java', 'public class K {\n  int a = 1;\n\n  int b = 1;\n  // a brand-new note\n  // spread over\n  // three lines\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const newRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(newRes.ok, false);
		assert.match(newRes.errors.join('\n'), /src\/K\.java: R1 .*new violation not in the base/);
	} finally {
		repo.cleanup();
	}
});

test('A /** above a statement is an ordinary block comment; on a declaration it is doc', () => {
	const doc3 = '\t/** line 1\n\t * line 2\n\t * line 3 */\n';
	const statements = 'export function f(a, b) {\n'
		+ doc3 + '\tfoo();\n'
		+ doc3 + '\tx = 2;\n'
		+ doc3 + '\tif (a) b();\n'
		+ '\t/** this.doThing(a); */\n\tbar();\n'
		+ doc3 + '\treturn;\n'
		+ '}\n';
	for (const file of ['zk/src/main/resources/web/js/zk/a.ts', 'zk/src/main/resources/web/js/zk/a.js']) {
		assert.deepEqual(cc.analyzeFile(file, statements).counts, { R1: 4, R6: 1 }, file);
	}

	const decls = 'export class A {\n' + doc3 + '\tm() {}\n}\n' + doc3 + 'export const c = 1;\n'
		+ 'export const api = {\n' + doc3 + '\tprop: 1,\n' + doc3 + '\tdecls,\n' + doc3 + '\tm() {},\n};\n'
		+ doc3 + 'zk.foo = function () {};\n' + doc3 + 'api[\'bar\'] = 2;\n'
		+ 'namespace N {\n' + doc3 + '\tconst inner = 1;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', decls).counts, {});
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', decls.replace(/namespace N[^]*$/, '')).counts, {});
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.d.ts', doc3 + 'export as namespace zk;\n').counts, {});
	const signatures = 'export interface S {\n' + doc3 + '\t[key: string]: unknown;\n' + doc3 + '\t(a: number): void;\n'
		+ doc3 + '\tnew (a: number): S;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', signatures).counts, {});
	const exportedAlias = 'namespace N {\n' + doc3 + '\texport import log = zk.log;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', exportedAlias).counts, {});

	const counted = 'import x from \'x\';\n' + doc3 + 'import y from \'y\';\n'
		+ doc3 + 'import req = require(\'x\');\n'
		+ 'namespace N {\n' + doc3 + '\timport alias = zk.log;\n}\n'
		+ 'export function g() {\n' + doc3 + '\tconst z = 1;\n\tif (z) {\n' + doc3 + '\t\tlet w = 2;\n\t}\n}\n'
		+ 'let v;\n' + doc3 + 'v = 2;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', counted).counts, { R1: 6 });
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', decls + doc3 + 'export interface I {}\n').counts, {});

	const css = '/* header */\n.a { color: red; }\n/** line 1\n * line 2\n * line 3 */\n.b { color: red; }\n';
	assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', css).counts, { R1: 1 });
});

test('Ratchet: a matched R1 run may not grow past its base run or share under half its lines', () => {
	const base = 'public class R {\n  int a = 1;\n  // alpha one\n  // alpha two\n  // alpha three\n  int b = 1;\n'
		+ '  // beta one\n  // beta two\n  // beta three\n  // beta four\n  int c = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/R.java': base });
	try {
		branch(repo, 'pr-grow');
		repo.write('src/R.java', base.replace('  // alpha three\n', '  // alpha three\n  // alpha four\n  // alpha five\n  // alpha six\n  // alpha seven\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const growRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(growRes.ok, false);
		assert.match(growRes.errors.join('\n'), /src\/R\.java: R1 .*new violation not in the base/);

		branch(repo, 'pr-replace');
		repo.write('src/R.java', base.replace('  // beta one\n  // beta two\n  // beta three\n  // beta four\n',
			'  // gamma one\n  // beta two\n  // gamma three\n  // gamma four\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const replaceRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(replaceRes.ok, false);
		assert.match(replaceRes.errors.join('\n'), /src\/R\.java: R1 .*new violation not in the base/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a stale exemption is an error only when the change touches exempt or its file', () => {
	const repo = initRatchetRepo({
		[cc.BASELINE_REL]: cc.formatBaseline({}, { 'vendor/v.js': 'third-party: Lib' }),
		'vendor/v.js': 'var x = 1;\n// temp\n',
		'src/X.java': X1,
		'src/Other.java': OTHER,
	});
	try {
		repo.write('vendor/v.js', 'var x = 1;\n');
		repo.commitAll('clean v.js on the base, leaving its entry stale');

		branch(repo, 'pr-other');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		const otherRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(otherRes.ok, true, otherRes.errors.join('\n'));
		assert.match(otherRes.warnings.join('\n'), /stale exemption "vendor\/v\.js"/);

		branch(repo, 'pr-baseline-only');
		repo.write('src/X.java', 'public class X {\n  int a = 1;\n}\n');
		const updateRes = cc.runUpdate(repo.dir);
		assert.equal(updateRes.ok, true, updateRes.errors.join('\n'));
		assert.match(updateRes.warnings.join('\n'), /stale exemption "vendor\/v\.js"/);
		const baselineOnlyRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(baselineOnlyRes.ok, true, baselineOnlyRes.errors.join('\n'));
		assert.match(baselineOnlyRes.warnings.join('\n'), /stale exemption "vendor\/v\.js"/);

		branch(repo, 'pr-file');
		repo.write('vendor/v.js', 'var x = 2;\n');
		const fileRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(fileRes.ok, false);
		assert.match(fileRes.errors.join('\n'), /stale exemption "vendor\/v\.js"/);

		branch(repo, 'pr-allowlist');
		setExempt(repo, { 'vendor/v.js': 'third-party: Lib v2' });
		const listRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(listRes.ok, false);
		assert.match(listRes.errors.join('\n'), /stale exemption "vendor\/v\.js"/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a same-change allowlist entry covers a new file only', () => {
	const repo = initRatchetRepo({ 'src/Own.java': OTHER });
	try {
		branch(repo, 'pr-vendor');
		repo.write('vendor/lib.js', '/* Copyright (c) 2020 External Author, MIT License */\nvar x = 1;\n// temp\n');
		repo.git('add', 'vendor/lib.js');
		setExempt(repo, { 'vendor/lib.js': 'third-party: Lib' });
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const vendorRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(vendorRes.ok, true, vendorRes.errors.join('\n'));

		branch(repo, 'pr-own');
		repo.write('src/Own.java', OTHER.replace('  int x = 1;\n', '  // temp\n  int x = 1;\n'));
		setExempt(repo, { 'src/Own.java': 'third-party: Fake' });
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const ownRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(ownRes.ok, false);
		assert.match(ownRes.errors.join('\n'), /src\/Own\.java: R5 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: with no --base, a branch off a version branch is checked against that branch', () => {
	const repo = initRatchetRepo({ 'src/X.java': OTHER, 'src/Other.java': OTHER });
	try {
		repo.git('checkout', '-q', '-b', '11.1');
		repo.write('src/X.java', X1);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('11.1 adds an R5 to X');
		repo.git('update-ref', 'refs/remotes/upstream/master', 'master');
		repo.git('update-ref', 'refs/remotes/upstream/11.1', '11.1');

		repo.git('checkout', '-q', '-b', 'pr-111', '11.1');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		repo.commitAll('touch another file');
		const res = cc.runRatchet({ root: repo.dir });
		assert.equal(res.ok, true, res.errors.join('\n'));
		const masterRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.match(masterRes.errors.join('\n'), /src\/X\.java: R5 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('The first comment is the header only when it carries a copyright or licence notice', () => {
	const js = '/*\nthis.a();\nconsole.log(x)\n*/\nlet a = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', js).counts, { R1: 1, R6: 1 });
	const java = '// foo.bar();\n// System.out.println(x);\npackage x;\nclass A {}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', java).counts, { R5: 1, R6: 1 });

	const potix = '/* A.java\n\n\tPurpose:\n\nCopyright (C) 2021 Potix Corporation. All Rights Reserved.\n*/\npackage x;\nclass A {}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', potix).counts, {});
	const prefixed = '\uFEFF#!/usr/bin/env node\n/* eslint-disable no-console */\n\'use strict\';\n'
		+ '// tool.js\n// does things\n// (c) 2026 Potix Corporation\nconst x = 1;\n';
	assert.deepEqual(cc.analyzeFile('scripts/tool.js', prefixed).counts, {});
});

test('A /** inside a function body is an ordinary comment', () => {
	const doc3 = '/** line 1\n * line 2\n * line 3 */\n';
	const log = '/** console.log(x) */\n';
	for (const doc of [doc3, log]) {
		const expected = doc === doc3 ? { R1: 3 } : { R5: 3 };
		const src = 'export class A {\n\tconstructor() {\n' + doc + '\t\tthis._x = 1;\n\t}\n}\n'
			+ 'export function f() {\n' + doc + '\tfunction g() {}\n' + '\treturn {\n' + doc + '\t\ta: g,\n\t};\n}\n';
		assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', src).counts, expected);
	}
	const kept = 'zk.foo = {\n' + doc3 + '\tbar: 1,\n};\nnamespace N {\n' + doc3 + '\texport function g(): void {}\n}\n'
		+ 'export class B {\n' + doc3 + '\tm(' + doc3 + 'a: number): void {}\n}\n'
		+ 'export function h() {\n\tclass L {\n' + doc3 + '\t\tm() {}\n\t}\n\treturn L;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', kept).counts, {});
});

test('Directives match only their exact forms; a multi-line directive is still checked for R6', () => {
	const js = (...lines) => cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', ['const a = 1;', ...lines, 'const b = 1;'].join('\n')).counts;
	assert.deepEqual(js('// a', '//# sourceMappingURL=a.js.map', '// c'), {});
	assert.deepEqual(js('// a', '//# sourceMappingURL=a.js.map is generated', '// c'), { R1: 1 });
	assert.deepEqual(js('// a', '//# sourceURL=a.js', '// c'), { R1: 1 });
	assert.deepEqual(js('// a', '/* eslint-env browser */', '// c'), { R1: 1 });
	assert.deepEqual(js('/* @internal */'), {});
	assert.deepEqual(js('/* @internal used by', '   the tests', '   only */'), { R1: 1 });
	assert.deepEqual(js('/* eslint-disable no-console', '   foo.bar(); */'), { R6: 1 });
});

test('Small forms of R2, R3, R4 and R5', () => {
	const java = (...lines) => {
		const src = ['public class A {'];
		for (const l of lines) src.push('  ' + l, '  int f' + src.length + ' = 0;');
		src.push('}');
		return cc.analyzeFile('zk/src/main/java/A.java', src.join('\n')).counts;
	};
	assert.deepEqual(java('// test.', '// temp!'), { R5: 2 });
	assert.deepEqual(java('/* package private */ void f() {}', '/*pkg*/ void g() {}'), { R3: 2 });
	assert.deepEqual(java('// -', '// —', '// …', '// · •'), { R4: 4 });
	assert.deepEqual(java('// ## Object ##', '// · · · · ·', '// • • •'), { R2: 3 });
	assert.deepEqual(java('// [ Object ]'), {});
});

test('Ratchet: an R1 run made only of comment lines the base has is not new', () => {
	const base = 'public class S {\n  int a = 1;\n  int moved = 1;\n  // line one\n  // line two\n  // line three\n'
		+ '  // line four\n  // line five\n  // line six\n  int b = 1;\n}\n';
	const split = base.replace('  int moved = 1;\n', '').replace('  // line three\n', '  // line three\n  int moved = 1;\n');
	const repo = initRatchetRepo({ 'src/S.java': base });
	try {
		branch(repo, 'pr-split');
		repo.write('src/S.java', split);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const splitRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(splitRes.ok, true, splitRes.errors.join('\n'));

		branch(repo, 'pr-split-add');
		repo.write('src/S.java', split.replace('  // line six\n', '  // line six\n  // line seven\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const addRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(addRes.ok, false);
		assert.match(addRes.errors.join('\n'), /src\/S\.java: R1 .*increased from 1 to 2/);

		branch(repo, 'pr-copy');
		repo.write('src/S.java', base.replace('  int b = 1;\n', '  int b = 1;\n  // line one\n  // line two\n  // line three\n'));
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const copyRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(copyRes.ok, false);
		assert.match(copyRes.errors.join('\n'), /src\/S\.java: R1 .*increased from 1 to 2/);
	} finally {
		repo.cleanup();
	}
});

test('A bare // between non-empty lines of a run is a paragraph break, not an empty comment', () => {
	const js = (...lines) => cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', ['const a = 1;', ...lines, 'const b = 1;'].join('\n')).counts;
	assert.deepEqual(js('// a', '//', '// b', '//', '// c'), { R1: 1 });
	assert.deepEqual(js('//'), { R4: 1 });
	assert.deepEqual(js('// a', '//', '//', '// b'), { R1: 1, R4: 2 });
});

test('Class members are doc owners wherever the class sits', () => {
	const doc3 = '/** line 1\n * line 2\n * line 3 */\n';
	const src = 'export function f(): void {\n\tzk.load(\'zul.wgt\', function () {\n\t\tzul.M = class extends zul.wgt.Popup {\n'
		+ doc3 + '\t\t\tm(): void {}\n\t\t};\n\t});\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', src).counts, {});
	const nested = 'export function f(): void {\n\tzk.load(\'zul.wgt\', function () {\n' + doc3 + '\t\tfunction g(): void {}\n\t\tg();\n\t});\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', nested).counts, { R1: 1 });
});

test('A class, or a variable or assignment holding a class expression, is a doc owner wherever it sits', () => {
	const doc3 = '/** line 1\n * line 2\n * line 3 */\n';
	const inLoad = body => 'export function f(): void {\n\tzk.load(\'zul.wgt\', function () {\n' + doc3 + body + '\t});\n}\n';
	for (const body of ['\t\tclass X extends zul.wgt.Popup {}\n', '\t\tconst X = class extends zul.wgt.Popup {};\n',
		'\t\tzul.X = class extends zul.wgt.Popup {};\n']) {
		assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', inLoad(body)).counts, {}, body);
	}
});

test('R6 catches commented-out CSS declarations and rules', () => {
	const css = (...lines) => cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', ['.a { color: blue; }', ...lines, '.b { color: blue; }'].join('\n')).counts;
	assert.deepEqual(css('.c {', '\t/* color: red; */', '}'), { R6: 1 });
	assert.deepEqual(css('/* .z-b { color: red; } */'), { R6: 1 });
	assert.deepEqual(css('/* .z-b {', '\tcolor: red;', '} */'), { R1: 1, R6: 3 });
	assert.deepEqual(css('/* --zk-foo: 1px; */'), { R6: 1 });
	assert.deepEqual(css('/* Note: keep this; it fixes ZK-1234 */', '.d {}', '/* --zk-foo: used by Marble */', '.e {}', '/* hover : a note; */'), {});
});

test('Ratchet: comments moved to another file are not new; a copy still is', () => {
	const method = '  void m() {\n    // step one\n    // step two\n    // step three\n    int x = 1;\n    // foo.bar();\n    int y = 2;\n  }\n';
	const a = 'public class A {\n  int a = 1;\n' + method + '  int b = 2;\n}\n';
	const repo = initRatchetRepo({ 'src/A.java': a });
	try {
		branch(repo, 'pr-move');
		repo.write('src/A.java', a.replace(method, ''));
		repo.write('src/B.java', 'public class B {\n' + method + '}\n');
		repo.git('add', '-A');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const moveRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(moveRes.ok, true, moveRes.errors.join('\n'));

		branch(repo, 'pr-copy');
		repo.write('src/B.java', 'public class B {\n' + method + '}\n');
		repo.git('add', '-A');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const copyRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(copyRes.ok, false);
		assert.match(copyRes.errors.join('\n'), /src\/B\.java: R1 .*increased from 0 to 1/);
		assert.match(copyRes.errors.join('\n'), /src\/B\.java: R6 .*increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('A doc comment whose whole body is a divider or section heading is R2', () => {
	const java = 'public class A {\n  /*******************/\n  int a;\n  /** -------- Getters -------- */\n  int b;\n'
		+ '  /**\n   * Returns b.\n   * ---\n   * Never null.\n   */\n  int c;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', java).counts, { R2: 2 });
	const ts = 'export class A {\n\t/** -------- Getters -------- */\n\ta = 1;\n\t/** ========== */\n\tb = 2;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', ts).counts, { R2: 2 });

	const r2Docs = [
		'/** ----- */',
		'/**\n * -----\n */',
		'/** · · · */',
		'/** • • • */',
		'/** *** */',
		'/** *** Getters *** */',
		'/******/',
		'/**\n ***\n */',
	];
	for (const doc of r2Docs) {
		const src = `public class A {\n  ${doc}\n  int a;\n}\n`;
		assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', src).counts, { R2: 1 }, doc);
	}

	const r4Docs = [
		'/****/',
		'/*****/',
		'/** * */',
		'/** ** */',
		'/** - */',
		'/** · · */',
	];
	for (const doc of r4Docs) {
		const src = `public class A {\n  ${doc}\n  int a;\n}\n`;
		assert.deepEqual(cc.analyzeFile('zk/src/main/java/A.java', src).counts, { R4: 1 }, doc);
	}
});

test('Ratchet: a file whose exemption changes counts as changed for the baseline', () => {
	const g = 'public class G {\n  int x = 1;\n  // foo.bar();\n}\n';
	const repo = initRatchetRepo({ 'src/G.java': g, 'src/Other.java': OTHER });
	try {
		branch(repo, 'pr-exempt');
		setExempt(repo, { 'src/G.java': 'third-party: Lib' });
		repo.git('add', '-A');
		const keptRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(keptRes.ok, false);
		assert.match(keptRes.errors.join('\n'), /src\/G\.java R6 baseline=1 actual=0/);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const droppedRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(droppedRes.ok, true, droppedRes.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: with no --base, merging origin/master checks against the merged master, not the older fork point', () => {
	const repo = initRatchetRepo({ 'src/X.java': X2, 'src/Other.java': OTHER });
	try {
		repo.git('checkout', '-q', '-b', 'pr-merge', 'master');
		repo.write('src/Other.java', OTHER.replace('1', '2'));
		repo.commitAll('pr touches Other');

		repo.git('checkout', '-q', 'master');
		repo.write('src/X.java', X1);
		repo.write('vendor/lib.js', '/* MIT License */\nvar x = 1;\n// temp\n');
		repo.commitAll('master adds third-party file and baseline drift');
		repo.git('update-ref', 'refs/remotes/origin/master', 'master');

		repo.git('checkout', '-q', 'pr-merge');
		repo.git('merge', '--no-edit', 'master');
		const res = cc.runRatchet({ root: repo.dir });
		assert.equal(res.ok, true, res.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: with no --base, a branch forked before the baseline landed still enforces origin/master tip', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/Clean.java', OTHER);
		repo.commitAll('initial without baseline');

		repo.git('checkout', '-q', '-b', 'pr-old');
		repo.write('src/New.java', 'public class New {\n  // temp\n}\n');
		repo.git('add', 'src/New.java');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('pr adds violation before baseline existed');

		repo.git('checkout', '-q', 'master');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('master adds baseline');
		repo.git('update-ref', 'refs/remotes/origin/master', 'master');

		repo.git('checkout', '-q', 'pr-old');
		const res = cc.runRatchet({ root: repo.dir });
		assert.equal(res.ok, false);
		assert.equal(res.isBootstrap, false);
		assert.match(res.errors.join('\n'), /src\/New\.java: R5 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: a branch forked before the baseline landed and lacking the file is told to rebase', () => {
	const repo = initTempGitRepo();
	try {
		repo.write('src/Clean.java', OTHER);
		repo.commitAll('initial without baseline');
		repo.git('checkout', '-q', '-b', 'pr-old');
		repo.write('src/Other.java', OTHER);
		repo.commitAll('pr work');

		repo.git('checkout', '-q', 'master');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('master adds baseline');
		repo.git('update-ref', 'refs/remotes/origin/master', 'master');

		repo.git('checkout', '-q', 'pr-old');
		const res = cc.runRatchet({ root: repo.dir });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /rebase/);
		assert.doesNotMatch(res.errors.join('\n'), /--update/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: completely rewriting a 3-line block comment fails Check A even when both end with */', () => {
	const base = 'public class B {\n  /*\n   * old text\n   */\n  int a = 1;\n}\n';
	const rewritten = 'public class B {\n  /*\n   * completely new text\n   */\n  int a = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/B.java': base });
	try {
		branch(repo, 'pr-rewrite');
		repo.write('src/B.java', rewritten);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/B\.java: R1 .*new violation not in the base/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: an unmatched R1 run with no non-empty lines fails Check A', () => {
	const separated = 'public class E {\n  // .\n  int a = 1;\n  // .\n  int b = 1;\n  // .\n  int c = 1;\n}\n';
	const adjacent = 'public class E {\n  // .\n  // .\n  // .\n  int a = 1;\n  int b = 1;\n  int c = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/E.java': separated });
	try {
		branch(repo, 'pr-adjacent');
		repo.write('src/E.java', adjacent);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/E\.java: R1 .*increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Multi-line empty non-doc block comments and loose /** are R4', () => {
	const plain = 'const a = 1;\n/*\n * */\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', plain).counts, { R4: 1 });
	const looseDoc = 'export function f() {\n\t/**\n\t * */\n\treturn 1;\n}\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', looseDoc).counts, { R4: 1 });
	const dotted = 'const a = 1;\n/*\n * .\n * .\n * */\nconst b = 1;\n';
	assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', dotted).counts, { R4: 1 });
});

test('R6 inside a multi-line block comment reports the code line, not the comment start line', () => {
	const top = '/*\nthis.a();\nconsole.log(x)\n*/\nlet a = 1;\n';
	const topR6 = cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', top).violations.filter(v => v.rule === 'R6');
	assert.deepEqual(topR6.map(v => v.line), [2]);

	const gapped = 'const a = 1;\n/*\n\n * foo.bar();\n */\nconst b = 2;\n';
	const gappedR6 = cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', gapped).violations.filter(v => v.rule === 'R6');
	assert.deepEqual(gappedR6.map(v => v.line), [4]);

	const directive = 'const a = 1;\n/*\neslint-disable no-console\nfoo.bar();\n*/\nconst b = 2;\n';
	const dirR6 = cc.analyzeFile('zk/src/main/resources/web/js/zk/a.js', directive).violations.filter(v => v.rule === 'R6');
	assert.deepEqual(dirR6.map(v => v.line), [4]);
});

test('A /** inside a class static block is an ordinary comment', () => {
	const doc3 = '/** line 1\n * line 2\n * line 3 */\n';
	const log = '/** console.log(x) */\n';
	for (const doc of [doc3, log]) {
		const expected = doc === doc3 ? { R1: 3 } : { R5: 3 };
		const src = 'export class A {\n\tstatic {\n'
			+ doc + '\t\tthis._x = 1;\n'
			+ doc + '\t\tfunction g() {}\n'
			+ '\t\tconst o = {\n' + doc + '\t\t\ta: g,\n\t\t};\n'
			+ '\t\tvoid o;\n\t}\n}\n';
		assert.deepEqual(cc.analyzeFile('zk/src/main/resources/web/js/zk/a.ts', src).counts, expected);
	}
});

test('Block-comment R6 keeps a CSS universal selector * after /* whitespace', () => {
	const css = '.a { color: blue; }\n/* * { color: red; } */\n.b { color: blue; }\n';
	assert.deepEqual(cc.analyzeFile('zul/src/main/resources/web/js/zul/wgt/css/a.css', css).counts, { R6: 1 });
});

test('Ratchet: Check A rejects new block-comment R6 rules with CSS universal selector *', () => {
	const base = '.a { color: blue; }\n';
	const repo = initRatchetRepo({ 'zul/src/main/resources/web/js/zul/wgt/css/a.css': base });
	try {
		for (const [name, comment] of [
			['pr-focus', '/* *:focus { outline: none; } */\n'],
			['pr-multiline-star', '/*\n * * { color: red; } */\n'],
		]) {
			branch(repo, name);
			repo.write('zul/src/main/resources/web/js/zul/wgt/css/a.css', base + comment);
			assert.equal(cc.runUpdate(repo.dir).ok, true);
			const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
			assert.equal(res.ok, false, name);
			assert.match(res.errors.join('\n'), /a\.css: R6 .* increased from 0 to 1/, name);
		}
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: with no --base, dotless numeric remote branches are ignored as base refs', () => {
	const repo = initRatchetRepo({ 'src/Clean.java': OTHER });
	try {
		repo.git('update-ref', 'refs/remotes/origin/master', 'master');
		repo.git('checkout', '-q', '-b', '6320', 'master');
		repo.write('src/Clean.java', 'public class Clean {\n  // temp\n  int x = 1;\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		repo.commitAll('pr 6320 adds violation');
		repo.git('update-ref', 'refs/remotes/origin/6320', 'HEAD');

		const res = cc.runRatchet({ root: repo.dir });
		assert.equal(res.ok, false);
		assert.match(res.errors.join('\n'), /src\/Clean\.java: R5 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: moving a clean TSDoc into a function body or merging clean 1-line comments fails Check A', () => {
	const tsBase = '/** alpha\n * beta\n * gamma */\nexport function f(): void {\n\tconst x = 1;\n\tvoid x;\n}\n';
	const tsMoved = 'export function f(): void {\n\t/** alpha\n\t * beta\n\t * gamma */\n\tconst x = 1;\n\tvoid x;\n}\n';
	const javaBase = 'public class M {\n  // one\n  int a = 1;\n  // two\n  int b = 1;\n  // three\n  int c = 1;\n}\n';
	const javaMerged = 'public class M {\n  // one\n  // two\n  // three\n  int a = 1;\n  int b = 1;\n  int c = 1;\n}\n';
	const repo = initRatchetRepo({
		'zk/src/main/resources/web/js/zk/a.ts': tsBase,
		'src/M.java': javaBase,
	});
	try {
		branch(repo, 'pr-move-tsdoc');
		repo.write('zk/src/main/resources/web/js/zk/a.ts', tsMoved);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const tsRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(tsRes.ok, false);
		assert.match(tsRes.errors.join('\n'), /a\.ts: R1 .* increased from 0 to 1/);

		branch(repo, 'pr-merge-lines');
		repo.write('src/M.java', javaMerged);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const javaRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(javaRes.ok, false);
		assert.match(javaRes.errors.join('\n'), /src\/M\.java: R1 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: converting JavaDoc code examples into // comments fails Check A (same-file and cross-file)', () => {
	const baseA = [
		'public class A {',
		'  /**',
		'   * Example:',
		'   * System.out.println(x);',
		'   * foo.bar();',
		'   */',
		'  public void m() {}',
		'}',
		'',
	].join('\n');
	const repo = initRatchetRepo({ 'src/A.java': baseA });
	try {
		branch(repo, 'pr-same-file');
		repo.write('src/A.java', 'public class A {\n  public void m() {\n    // System.out.println(x);\n    int a = 1;\n    // foo.bar();\n  }\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const sameRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(sameRes.ok, false);
		assert.match(sameRes.errors.join('\n'), /src\/A\.java: R5 .* increased from 0 to 1/);
		assert.match(sameRes.errors.join('\n'), /src\/A\.java: R6 .* increased from 0 to 1/);

		branch(repo, 'pr-cross-file');
		repo.write('src/A.java', 'public class A {\n  public void m() {}\n}\n');
		repo.write('src/B.java', 'public class B {\n  public void m() {\n    // System.out.println(x);\n    int a = 1;\n    // foo.bar();\n  }\n}\n');
		repo.git('add', 'src/B.java');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const crossRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(crossRes.ok, false);
		assert.match(crossRes.errors.join('\n'), /src\/B\.java: R5 .* increased from 0 to 1/);
		assert.match(crossRes.errors.join('\n'), /src\/B\.java: R6 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: cross-rule laundering (R1 to R5) and stripping R1 around R6 to clone R6 fail Check A', () => {
	const baseL = 'public class L {\n  /*\n   * temp\n   * line 2\n   */\n  int a = 1;\n}\n';
	const baseA = 'public class A {\n  /*\n   * foo.bar();\n   * line 2\n   */\n  int a = 1;\n}\n';
	const repo = initRatchetRepo({ 'src/L.java': baseL, 'src/A.java': baseA });
	try {
		branch(repo, 'pr-r1-to-r5');
		repo.write('src/L.java', 'public class L {\n  // temp\n  int a = 1;\n}\n');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const launderRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(launderRes.ok, false);
		assert.match(launderRes.errors.join('\n'), /src\/L\.java: R5 .* increased from 0 to 1/);

		branch(repo, 'pr-strip-r1-clone-r6');
		repo.write('src/A.java', 'public class A {\n  // foo.bar();\n  int a = 1;\n}\n');
		repo.write('src/B.java', 'public class B {\n  // foo.bar();\n  int b = 1;\n}\n');
		repo.git('add', 'src/B.java');
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const cloneRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(cloneRes.ok, false);
		assert.match(cloneRes.errors.join('\n'), /src\/B\.java: R6 .* increased from 0 to 1/);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: splitting a 6-line R1 run with repeated lines still passes Check A', () => {
	const base = [
		'public class S {',
		'  int a = 1;',
		'  // step',
		'  // step',
		'  // step',
		'  // alpha',
		'  // step',
		'  // beta',
		'  int b = 1;',
		'}',
		'',
	].join('\n');
	const split = [
		'public class S {',
		'  // step',
		'  // step',
		'  // step',
		'  int a = 1;',
		'  // alpha',
		'  // step',
		'  // beta',
		'  int b = 1;',
		'}',
		'',
	].join('\n');
	const repo = initRatchetRepo({ 'src/S.java': base });
	try {
		branch(repo, 'pr-split-repeated');
		repo.write('src/S.java', split);
		assert.equal(cc.runUpdate(repo.dir).ok, true);
		const res = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(res.ok, true, res.errors.join('\n'));
	} finally {
		repo.cleanup();
	}
});

test('CLI main returns exit 2 when --update runs outside a git repository', () => {
	const nonGitDir = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-comments-nongit-'));
	try {
		assert.equal(cc.main(['--root', nonGitDir, '--update']), 2);
	} finally {
		fs.rmSync(nonGitDir, { recursive: true, force: true });
	}
});

test('CLI main returns exit 2 when HEAD has no merge-base with --base', () => {
	const repo = initRatchetRepo({ 'src/A.java': OTHER });
	try {
		repo.git('checkout', '--orphan', 'unrelated');
		repo.git('rm', '-rf', '-q', '.');
		repo.write('src/B.java', OTHER);
		repo.commitAll('orphan commit');
		assert.equal(cc.main(['--root', repo.dir, '--base', 'master']), 2);
	} finally {
		repo.cleanup();
	}
});

test('Ratchet: CRLF line endings in config/comment-baseline.json still pass canonical format check', () => {
	const repo = initRatchetRepo({ 'src/X.java': X1, 'src/Other.java': OTHER });
	try {
		const bp = path.join(repo.dir, cc.BASELINE_REL);
		const lf = fs.readFileSync(bp, 'utf8');
		branch(repo, 'pr-crlf');
		fs.writeFileSync(bp, lf.replace(/\n/g, '\r\n'), 'utf8');
		const okRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(okRes.ok, true, okRes.errors.join('\n'));

		fs.writeFileSync(bp, JSON.stringify(JSON.parse(lf), undefined, 4).replace(/\n/g, '\r\n') + '\r\n', 'utf8');
		const badRes = cc.runRatchet({ root: repo.dir, baseArg: 'master' });
		assert.equal(badRes.ok, false);
		assert.match(badRes.errors.join('\n'), /not canonically formatted/);
	} finally {
		repo.cleanup();
	}
});
