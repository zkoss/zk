/* check-tsc.test.mjs

        Purpose:
                Tests for scripts/check-tsc.js.

        Description:

        History:
                Fri Dec 25 16:26:22 CST 2026, Created by peakerlee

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
const ct = require('./check-tsc.js');

// The repository is <tmp>/repo, so that <tmp>/outside lies outside its root.
function initTempGitRepo(branch = 'master') {
	const parent = fs.mkdtempSync(path.join(os.tmpdir(), 'zk-check-tsc-'));
	const dir = path.join(parent, 'repo');
	fs.mkdirSync(dir);
	const git = (...args) => execFileSync('git', ['-C', dir, ...args], {
		encoding: 'utf8',
		stdio: ['ignore', 'pipe', 'pipe'],
	});
	git('init', '-b', branch);
	git('config', 'user.email', 'test@potix.com');
	git('config', 'user.name', 'Test');
	const write = (base, rel, content) => {
		const full = path.join(base, rel);
		fs.mkdirSync(path.dirname(full), { recursive: true });
		fs.writeFileSync(full, content, 'utf8');
	};
	return {
		dir,
		git,
		write(rel, content) {
			write(dir, rel, content);
		},
		writeOutside(rel, content) {
			write(parent, rel, content);
		},
		read(rel) {
			return fs.readFileSync(path.join(dir, rel), 'utf8');
		},
		commitAll(msg) {
			git('add', '-A');
			git('commit', '-q', '-m', msg);
		},
		cleanup() {
			fs.rmSync(parent, { recursive: true, force: true });
		},
	};
}

function withRepo(fn, branch) {
	const repo = initTempGitRepo(branch);
	try {
		fn(repo);
	} finally {
		repo.cleanup();
	}
}

// "lib" only keeps the fixture fast; the default would load the DOM typings for every program.
const TSCONFIG = JSON.stringify({
	compilerOptions: { strict: true, noImplicitAny: false, noEmit: true, lib: ['es5'], types: [] },
	include: ['a', 'b'],
}, null, 2) + '\n';
const IMPLICIT = 'export function f(p) { return p; }\n';
const TYPED = 'export function f(p: number): number { return p; }\n';

// a/m.ts and b/m.ts with one noImplicitAny error each, and their baseline, committed on the first branch.
function seed(repo, { a = IMPLICIT, b = IMPLICIT } = {}) {
	repo.write('tsconfig.json', TSCONFIG);
	repo.write('a/m.ts', a);
	repo.write('b/m.ts', b);
	const upd = ct.runUpdate(repo.dir);
	assert.equal(upd.ok, true, upd.errors.join('\n'));
	repo.commitAll('seed');
}

function capture(fn) {
	const saved = { log: console.log, error: console.error };
	const out = { stdout: '', stderr: '' };
	console.log = (...args) => { out.stdout += args.join(' ') + '\n'; };
	console.error = (...args) => { out.stderr += args.join(' ') + '\n'; };
	try {
		out.code = fn();
	} finally {
		Object.assign(console, saved);
	}
	return out;
}

const errorsOf = res => res.errors.join('\n');

test('--update writes the canonical baseline, zero counts omitted; an equal tree passes', () => {
	withRepo(repo => {
		seed(repo, { b: TYPED });
		assert.equal(repo.read(ct.BASELINE_REL), '{\n  "a": 1\n}\n');
		const out = capture(() => ct.main(['--root', repo.dir]));
		assert.equal(out.code, 0, out.stderr);
		assert.match(out.stdout, /^check-tsc passed for .*repo: a 1\/1$/m);
	});
});

test('A tsc error fails the root, printed as tsc prints it, and --update is refused', () => {
	withRepo(repo => {
		seed(repo);
		repo.write('b/bad.ts', 'export const n: number = "x";\n');
		const out = capture(() => ct.main(['--root', repo.dir]));
		assert.equal(out.code, 1);
		assert.match(out.stderr, /^b\/bad\.ts\(1,14\): error TS2322: Type 'string' is not assignable to type 'number'\.$/m);
		assert.doesNotMatch(out.stderr, /noImplicitAny/);

		const before = repo.read(ct.BASELINE_REL);
		repo.write('a/m.ts', TYPED);
		const upd = capture(() => ct.main(['--root', repo.dir, '--update']));
		assert.equal(upd.code, 1);
		assert.match(upd.stderr, /--update refused/);
		assert.equal(repo.read(ct.BASELINE_REL), before);
	});
});

test('A rise fails naming the module and the counts, and lists the errors in the files the change touches', () => {
	withRepo(repo => {
		seed(repo);
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('a/n.ts', 'export const g = function (q) { return q; };\n');
		repo.commitAll('rise');
		repo.write('a/u.ts', 'export const h = function (r) { return r; };\n');
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, false);
		const out = errorsOf(res);
		assert.match(out, /^a: noImplicitAny errors 3 above the baseline 1$/m);
		assert.match(out, /^ {2}a\/u\.ts\(1,28\): error TS7006: Parameter 'r' /m);
		assert.match(out, /^ {2}a\/n\.ts\(1,28\): error TS7006: Parameter 'q' implicitly has an 'any' type\.$/m);
		assert.doesNotMatch(out, /a\/m\.ts/);
		assert.doesNotMatch(out, /^b:/m);
	});
});

test('A rise recorded by --update still fails against the merge-base entry', () => {
	withRepo(repo => withRepo(other => {
		seed(repo);
		seed(other);
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('a/n.ts', IMPLICIT);
		assert.equal(ct.runUpdate(repo.dir).ok, true);
		repo.commitAll('rise and record it');
		const res = ct.runCheck(repo.dir, [repo.dir, other.dir]);
		assert.equal(res.ok, false);
		assert.match(errorsOf(res), /^a: noImplicitAny errors 2 above the merge-base entry 1$/m);
		assert.match(errorsOf(res), /^ {2}a\/n\.ts\(1,19\): error TS7006: /m);
	}, 'topic'));
});

test('A drop in a module the branch touches fails until --update writes the new count', () => {
	withRepo(repo => {
		seed(repo);
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('a/m.ts', TYPED);
		repo.commitAll('drop');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^a: noImplicitAny errors 0 below the baseline 1; run "node .*check-tsc\.js --root \. --update"$/m);

		const upd = capture(() => ct.main(['--root', repo.dir, '--update']));
		assert.equal(upd.code, 0, upd.stderr);
		assert.match(upd.stdout, /a 1 -> 0/);
		assert.equal(repo.read(ct.BASELINE_REL), '{\n  "b": 1\n}\n');
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, true, errorsOf(res));
	});
});

const NOTES = repo => repo.write('README.md', 'notes\n');

// master with b/m.ts typed but its entry left at 1, then "topic" off it changing what change() writes.
function withDrift(fn, change = NOTES) {
	withRepo(repo => {
		seed(repo);
		repo.write('b/m.ts', TYPED);
		repo.commitAll('drop without --update');
		repo.git('checkout', '-q', '-b', 'topic');
		change(repo);
		repo.commitAll('topic');
		fn(repo);
	});
}

for (const input of ['tsconfig.json', 'a/tsconfig.build.json', 'a/x/package.json', 'package-lock.json']) {
	test(`A change to ${input} excuses no drop`, () => {
		withDrift(repo => {
			assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 1/m);
		}, repo => repo.write(input, input === 'tsconfig.json' ? TSCONFIG.replace('"noEmit": true', '"noEmit": true,\n    "noImplicitReturns": true') : '{}\n'));
	});
}

test('A drop passes when no input changed and the entry is the base one: drift left on the base', () => {
	withDrift(repo => {
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, true, errorsOf(res));
	});
});

test('A drop where the branch changed the module entry fails unless the count is exact', () => {
	withDrift(repo => {
		repo.write(ct.BASELINE_REL, '{\n  "a": 1,\n  "b": 2\n}\n');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 2/m);
		repo.commitAll('edit the entry');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 2/m);

		repo.write(ct.BASELINE_REL, '{\n  "a": 1\n}\n');
		repo.commitAll('exact entry');
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, true, errorsOf(res));
	});
});

test('A module missing from the baseline counts as 0: one error there fails', () => {
	withRepo(repo => {
		seed(repo, { b: TYPED });
		repo.write('b/m.ts', IMPLICIT);
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 1 above the baseline 0$/m);
	});
});

test('Errors in files outside the root or under node_modules are not counted', () => {
	withRepo(repo => {
		seed(repo);
		repo.write('node_modules/dep/index.ts', 'export function g(p) { return p; }\n');
		repo.writeOutside('outside/x.ts', 'export function h(p) { return p; }\n');
		repo.write('a/use.ts', "import { g } from 'dep';\nimport { h } from '../../outside/x';\nexport const k = [g, h];\n");
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, true, errorsOf(res));

		// The same content inside a module is counted.
		repo.write('a/dep.ts', 'export function g(p) { return p; }\n');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^a: noImplicitAny errors 2 above the baseline 1$/m);
	});
});

test('A drop another module gets from the branch through types fails until --update', () => {
	withRepo(repo => {
		seed(repo, {
			a: 'export function on(cb: any): void { cb(1); }\n',
			b: "import { on } from '../a/m';\non(function (p) { return p; });\n",
		});
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('a/m.ts', 'export function on(cb: (p: number) => unknown): void { cb(1); }\n');
		repo.commitAll('type the callback');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 1/);

		assert.equal(ct.runUpdate(repo.dir).ok, true);
		const res = ct.runCheck(repo.dir);
		assert.equal(res.ok, true, errorsOf(res));
	});
});

test('A drop caused only by deleting a file fails', () => {
	withRepo(repo => {
		// The property typed any hides the type the index signature gives p.
		repo.write('a/sig.d.ts', 'interface Handlers { run: any }\n');
		repo.write('b/sig.d.ts', 'interface Handlers { [name: string]: (p: number) => void }\n');
		seed(repo, { a: TYPED, b: 'export const h: Handlers = { run(p) {} };\n' });
		repo.git('checkout', '-q', '-b', 'topic');
		repo.git('rm', '-q', 'a/sig.d.ts');
		repo.commitAll('delete');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 1/);
	});
});

test('A drop caused by an untracked source file fails', () => {
	withRepo(repo => {
		repo.write('a/h.d.ts', 'interface Handlers { [name: string]: any }\n');
		seed(repo, { a: TYPED, b: 'export const h: Handlers = { run(p) { return p; } };\n' });
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write('a/run.d.ts', 'interface Handlers { run(p: number): number }\n');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 1/);
	});
});

test('A base without a baseline file excuses no drop', () => {
	withRepo(repo => {
		repo.write('tsconfig.json', TSCONFIG);
		repo.write('a/m.ts', IMPLICIT);
		repo.write('b/m.ts', TYPED);
		repo.commitAll('no baseline');
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write(ct.BASELINE_REL, '{\n  "a": 1,\n  "b": 1\n}\n');
		repo.commitAll('first baseline');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^b: noImplicitAny errors 0 below the baseline 1/);
	});
});

test('An invalid baseline on the base fails, named as the base file', () => {
	withRepo(repo => {
		seed(repo);
		const valid = repo.read(ct.BASELINE_REL);
		repo.write(ct.BASELINE_REL, '{\n');
		repo.commitAll('broken');
		repo.git('checkout', '-q', '-b', 'topic');
		repo.write(ct.BASELINE_REL, valid);
		assert.match(errorsOf(ct.runCheck(repo.dir)), /^base [0-9a-f]{10}:config\/tsc-baseline\.json is not valid JSON/);
	});
});

test('Without a base ref a drop fails, and so does a rise', () => {
	withRepo(repo => {
		seed(repo);
		repo.write('a/m.ts', TYPED);
		const drop = capture(() => ct.main(['--root', repo.dir]));
		assert.equal(drop.code, 1);
		assert.match(drop.stderr, /a: noImplicitAny errors 0 below the baseline 1; no base found \(.*\), and --update records the drop/);

		repo.write('b/n.ts', IMPLICIT);
		const rise = capture(() => ct.main(['--root', repo.dir]));
		assert.equal(rise.code, 1);
		assert.match(rise.stderr, /b: noImplicitAny errors 2 above the baseline 1/);
	}, 'topic');
});

test('An input changed in one root excuses no drop in another', () => {
	withDrift(x => withRepo(y => {
		seed(y);
		y.git('checkout', '-q', '-b', 'topic');
		const alone = capture(() => ct.main(['--root', x.dir, '--root', y.dir]));
		assert.equal(alone.code, 0, alone.stderr);

		y.write('a/n.ts', TYPED);
		y.commitAll('input');
		const both = capture(() => ct.main(['--root', x.dir, '--root', y.dir]));
		assert.equal(both.code, 1);
		assert.match(both.stderr, /b: noImplicitAny errors 0 below the baseline 1/);
	}));
});

test('A root with no base excuses no drop in another', () => {
	withDrift(x => withRepo(y => {
		seed(y);
		const out = capture(() => ct.main(['--root', x.dir, '--root', y.dir]));
		assert.equal(out.code, 1);
		assert.match(out.stderr, /b: noImplicitAny errors 0 below the baseline 1; no base found/);
	}, 'topic'));
});

test('--root repeats: each root is checked in order against its own baseline', () => {
	withRepo(r1 => withRepo(r2 => {
		seed(r1);
		seed(r2, { a: TYPED });
		const pass = capture(() => ct.main(['--root', r1.dir, '--root', r2.dir]));
		assert.equal(pass.code, 0, pass.stderr);
		const lines = pass.stdout.trim().split('\n');
		assert.equal(lines.length, 2);
		assert.match(lines[0], /^check-tsc passed for .*: a 1\/1, b 1\/1$/);
		assert.match(lines[1], /^check-tsc passed for .*: b 1\/1$/);

		r2.write('a/m.ts', IMPLICIT);
		const fail = capture(() => ct.main(['--root', r1.dir, '--root', r2.dir]));
		assert.equal(fail.code, 1);
		assert.match(fail.stdout, /a 1\/1, b 1\/1/);
		assert.match(fail.stderr, /a: noImplicitAny errors 1 above the baseline 0/);
	}));
});

test('A missing, invalid or non-canonical baseline fails with the --update hint', () => {
	withRepo(repo => {
		seed(repo);
		fs.rmSync(path.join(repo.dir, ct.BASELINE_REL));
		assert.match(errorsOf(ct.runCheck(repo.dir)), /config\/tsc-baseline\.json is missing; run ".*--update"/);
		repo.write(ct.BASELINE_REL, '{"a": "1"}\n');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /invalid count for "a"[\s\S]*--update/);
		repo.write(ct.BASELINE_REL, '{"a": 1, "b": 1}\n');
		assert.match(errorsOf(ct.runCheck(repo.dir)), /not canonically formatted; run ".*--update"/);
	});
});

test('CLI main rejects unknown options and a --root without a value', () => {
	const out = capture(() => [ct.main(['--bogus']), ct.main(['extra']), ct.main(['--root'])]);
	assert.deepEqual(out.code, [2, 2, 2]);
});
