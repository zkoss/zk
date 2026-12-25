/* check-java-lint.js

        Purpose:
                Count each module's Java lint warnings against a committed baseline, so that no
                module gains one unnoticed.

        Description:
                Each module's lintJava task writes the javac and Error Prone output of its main
                sources to a report, and its checkstyleMain an XML report, which checkJavaLint passes
                here. config/java-lint-baseline.json holds each module's count per check ("javac:<lint
                category>", "errorprone:<check>", "checkstyle:<module id, else check name>"); a
                missing entry is 0. A bracketed name starting with an upper-case letter is an Error
                Prone check, any other a javac lint category. Only Checkstyle's severity="warning"
                entries count: an error fails checkstyleMain, and an info is not enforced.
                A count above its entry fails, and one below it too unless the change leaves the
                module untouched, its entry as on the base, and what decides the counts as on the
                base: build.gradle, config/errorprone/checks-off.txt, config/checkstyle/checkstyle.xml
                and suppressions.xml, and this script. Only a warning located in a .java file under
                the module's directory counts: not one with no location, in a jar or elsewhere, nor
                one under a build/ directory (generated code).

        Usage:
                node scripts/check-java-lint.js --report <module>=<file>... [--root <dir>] [--base <rev>] [--update]
                  --report <module>=<file>  a report of the module, its directory relative to the
                                root, Checkstyle's when <file> ends in .xml, else javac's; one or
                                more, from Gradle: ./gradlew checkJavaLint
                  --root <dir>  repository to check (default: the checkout holding this script)
                  --base <rev>  base to compare with (default: nearest master or N.N version
                                branch on upstream, else on origin, else a local master; without one,
                                HEAD, which leaves a committed drop unchecked)
                  --update      rewrite config/java-lint-baseline.json from the actual counts
                                (./gradlew checkJavaLint -PjavaLintUpdate)
                Exit: 0 = pass · 1 = a count the baseline does not allow · 2 = usage error, a missing
                      report, or no base found

        History:
                Fri Dec 25 16:34:15 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
'use strict';

const fs = require('fs');
const path = require('path');
const { gitExec, gitShowOptional, resolveBaseRef, getChanges, isPlainObject } = require('./check-comments.js');

const BASELINE_REL = 'config/java-lint-baseline.json';
const UPDATE_HINT = './gradlew checkJavaLint -PjavaLintUpdate';
// These decide what counts, so changing one can change the counts of an untouched module.
const COUNTING_RELS = ['build.gradle', 'config/errorprone/checks-off.txt', 'config/checkstyle/checkstyle.xml',
	'config/checkstyle/suppressions.xml', 'scripts/check-java-lint.js'];
const MAX_FINDINGS = 20;

// The first line of a javac diagnostic located in a source file: "<file>.java[:<line>]: warning: ".
const WARNING_RE = /^(\S.*?\.java)(?::(\d+))?: warning: (?:\[([\w-]+)\] )?(.*)$/;
const KEY_RE = /^[a-z]+:\S+$/;
const BUILD_DIR_RE = /(?:^|\/)build\//;
const CHECKSTYLE_FILE_RE = /<file name="([^"]*)"\s*(?:\/>|>([\s\S]*?)<\/file>)/g;
const CHECKSTYLE_ERROR_RE = /<error\b([^>]*?)\/?>/g;
const XML_ATTR_RE = /([\w-]+)="([^"]*)"/g;
const XML_ENTITIES = { lt: '<', gt: '>', quot: '"', apos: "'", amp: '&' };

// The repository-relative path of a .java file under the module's directory, outside build/; else undefined.
function moduleSource(root, module, file) {
	const rel = path.relative(root, file).split(path.sep).join('/');
	return rel.startsWith(`${module}/`) && rel.endsWith('.java') && !BUILD_DIR_RE.test(rel) ? rel : undefined;
}

// Each warning of a module's javac report in a source file of the module: its check key, file, line and message.
function parseJavacReport(root, module, text) {
	const findings = [];
	for (const line of text.split(/\r?\n/)) {
		const m = WARNING_RE.exec(line);
		if (!m) continue;
		const [, file, lineNo, category, message] = m;
		const rel = moduleSource(root, module, file);
		if (!rel) continue;
		findings.push({
			key: /^[A-Z]/.test(category) ? `errorprone:${category}` : `javac:${category || 'uncategorized'}`,
			file: rel,
			line: lineNo ? Number(lineNo) : undefined,
			message: category ? `[${category}] ${message}` : message,
		});
	}
	return findings;
}

function decodeXml(value) {
	return value.replace(/&(?:#x([0-9a-f]+)|#(\d+)|(\w+));/gi, (all, hex, dec, name) =>
		hex ? String.fromCodePoint(parseInt(hex, 16)) : dec ? String.fromCodePoint(Number(dec)) : XML_ENTITIES[name] ?? all);
}

// Each severity="warning" entry of a module's Checkstyle XML report in a source file of the module.
function parseCheckstyleReport(root, module, text) {
	const findings = [];
	for (const [, name, body = ''] of text.matchAll(CHECKSTYLE_FILE_RE)) {
		const rel = moduleSource(root, module, decodeXml(name));
		if (!rel) continue;
		for (const [, attrText] of body.matchAll(CHECKSTYLE_ERROR_RE)) {
			const attrs = Object.fromEntries(Array.from(attrText.matchAll(XML_ATTR_RE), ([, k, v]) => [k, decodeXml(v)]));
			if (attrs.severity !== 'warning') continue;
			// source is the module's id, else the check's class name
			const source = attrs.source || '';
			const check = source.includes('.') ? source.split('.').pop().replace(/Check$/, '') : source;
			findings.push({
				key: `checkstyle:${check}`,
				file: rel,
				line: attrs.line ? Number(attrs.line) : undefined,
				message: `[${check}] ${attrs.message}`,
			});
		}
	}
	return findings;
}

// Each module's findings, from the reports Gradle passes.
function readReports(root, reports) {
	const byModule = {};
	for (const { module, file } of reports) {
		if (!fs.existsSync(file)) throw new Error(`no report for ${module}: ${file} does not exist (run ./gradlew checkJavaLint)`);
		const parse = file.endsWith('.xml') ? parseCheckstyleReport : parseJavacReport;
		(byModule[module] = byModule[module] || []).push(...parse(root, module, fs.readFileSync(file, 'utf8')));
	}
	return byModule;
}

function countFindings(findings) {
	const counts = {};
	for (const { key } of findings) counts[key] = (counts[key] || 0) + 1;
	return counts;
}

function formatBaseline(countsByModule) {
	const lines = [];
	for (const module of Object.keys(countsByModule).sort()) {
		const ordered = {};
		for (const key of Object.keys(countsByModule[module]).sort()) {
			if (countsByModule[module][key]) ordered[key] = countsByModule[module][key];
		}
		if (Object.keys(ordered).length > 0) lines.push(`  ${JSON.stringify(module)}: ${JSON.stringify(ordered)}`);
	}
	return lines.length === 0 ? '{}\n' : `{\n${lines.join(',\n')}\n}\n`;
}

function parseBaseline(text, label = BASELINE_REL) {
	let parsed;
	try {
		parsed = JSON.parse(text);
	} catch (e) {
		return { baseline: {}, errors: [`${label} is not valid JSON: ${e.message}`] };
	}
	if (!isPlainObject(parsed)) return { baseline: {}, errors: [`${label} must be a JSON object`] };
	const errors = [];
	for (const [module, counts] of Object.entries(parsed)) {
		if (!isPlainObject(counts)) {
			errors.push(`${label}: invalid entry for "${module}" (must be an object of counts)`);
			continue;
		}
		for (const [key, n] of Object.entries(counts)) {
			if (!KEY_RE.test(key) || !Number.isInteger(n) || n < 0) {
				errors.push(`${label}: invalid count for "${module}" ${JSON.stringify(key)}: ${JSON.stringify(n)}`);
			}
		}
	}
	return { baseline: parsed, errors };
}

function sameEntry(a = {}, b = {}) {
	return Object.keys({ ...a, ...b }).every(key => (a[key] || 0) === (b[key] || 0));
}

// The findings of a raised count, those in a file the change touches first.
function describeFindings(findings, changed) {
	const own = findings.filter(f => changed.has(f.file));
	const shown = (own.length > 0 ? own : findings).slice(0, MAX_FINDINGS);
	const lines = shown.map(f => `\n    ${f.file}${f.line ? `:${f.line}` : ''}: ${f.message}`);
	const rest = findings.length - shown.length;
	if (rest > 0) lines.push(`\n    (and ${rest} more)`);
	return lines.join('');
}

// The paths the working tree changes since the merge-base, untracked files included.
function changedPaths(root, mergeBase) {
	const untracked = gitExec(root, ['-c', 'core.quotePath=false', 'ls-files', '-z', '--others', '--exclude-standard']);
	return new Set([...getChanges(root, mergeBase).changed, ...untracked.split('\0').filter(Boolean)]);
}

function runCheck(root, reports, baseArg) {
	const baselinePath = path.join(root, BASELINE_REL);
	if (!fs.existsSync(baselinePath)) {
		return { ok: false, errors: [`${BASELINE_REL} is missing; run "${UPDATE_HINT}" to generate it`] };
	}
	const text = fs.readFileSync(baselinePath, 'utf8');
	const { baseline, errors } = parseBaseline(text);
	if (errors.length > 0) return { ok: false, errors };

	const findings = readReports(root, reports);
	let base;
	let note;
	try {
		base = resolveBaseRef(root, baseArg);
	} catch (e) {
		if (baseArg !== undefined) throw e;
		base = 'HEAD';
		note = 'no master or N.N branch to compare with: HEAD is the base, so a committed drop is not checked';
	}
	let mergeBase;
	try {
		mergeBase = gitExec(root, ['merge-base', base, 'HEAD']).trim();
	} catch {
		throw new Error(`cannot find merge-base between ${base} and HEAD (the base commit must be fetched; a shallow checkout may lack it)`);
	}
	const changed = changedPaths(root, mergeBase);
	const baseText = gitShowOptional(root, mergeBase, BASELINE_REL);
	let baseBaseline;
	if (baseText !== undefined) {
		const parsed = parseBaseline(baseText, `base ${mergeBase.slice(0, 10)}:${BASELINE_REL}`);
		if (parsed.errors.length > 0) return { ok: false, errors: parsed.errors };
		baseBaseline = parsed.baseline;
	}

	let raised = false;
	let lowered = false;
	const countingChanged = COUNTING_RELS.some(rel => changed.has(rel));
	for (const module of Array.from(new Set([...Object.keys(baseline), ...Object.keys(findings)])).sort()) {
		const moduleFindings = findings[module] || [];
		const counts = countFindings(moduleFindings);
		const entry = baseline[module] || {};
		// A drop in an untouched module is drift left on the base; a rise is never excused.
		const mayDrop = baseBaseline !== undefined && !countingChanged
			&& !Array.from(changed).some(p => p.startsWith(`${module}/`)) && sameEntry(entry, baseBaseline[module]);
		for (const key of Object.keys({ ...entry, ...counts }).sort()) {
			const actual = counts[key] || 0;
			const expected = entry[key] || 0;
			if (actual > expected) {
				errors.push(`${module}: ${key} ${actual} is above the baseline ${expected}`
					+ describeFindings(moduleFindings.filter(f => f.key === key), changed));
				raised = true;
			} else if (actual < expected && !mayDrop) {
				errors.push(`${module}: ${key} ${actual} is below the baseline ${expected}`);
				lowered = true;
			}
		}
	}
	if (raised) errors.push(`Fix the new warnings, or record a needed one with "${UPDATE_HINT}"`);
	if (lowered) errors.push(`Run "${UPDATE_HINT}" to lower ${BASELINE_REL} to the actual counts`);
	if (errors.length === 0 && text.replace(/\r\n/g, '\n') !== formatBaseline(baseline)) {
		errors.push(`${BASELINE_REL} is not canonically formatted; run "${UPDATE_HINT}"`);
	}
	return { ok: errors.length === 0, errors, modules: Object.keys(findings).length, base, note };
}

function runUpdate(root, reports) {
	const counts = {};
	for (const [module, findings] of Object.entries(readReports(root, reports))) counts[module] = countFindings(findings);
	const baselinePath = path.join(root, BASELINE_REL);
	fs.mkdirSync(path.dirname(baselinePath), { recursive: true });
	fs.writeFileSync(baselinePath, formatBaseline(counts), 'utf8');
	return { ok: true, errors: [], modules: Object.keys(counts).length };
}

function parseCliArgs(argv) {
	const opts = { mode: 'check', root: path.resolve(__dirname, '..'), reports: [] };
	for (let i = 0; i < argv.length; i++) {
		const a = argv[i];
		if (a === '--root') {
			if (i + 1 >= argv.length) throw new Error('missing value for --root');
			opts.root = path.resolve(argv[++i]);
		} else if (a === '--base') {
			if (i + 1 >= argv.length) throw new Error('missing value for --base');
			opts.base = argv[++i];
		} else if (a === '--report') {
			const m = i + 1 < argv.length && /^([^=]+)=(.+)$/.exec(argv[++i]);
			if (!m) throw new Error('--report takes <module>=<file>');
			opts.reports.push({ module: m[1], file: path.resolve(m[2]) });
		} else if (a === '--update') {
			opts.mode = 'update';
		} else if (a.startsWith('-')) {
			throw new Error(`unknown option: ${a}`);
		} else {
			throw new Error(`unexpected argument: ${a}`);
		}
	}
	if (opts.reports.length === 0) throw new Error('no --report given; run ./gradlew checkJavaLint');
	return opts;
}

function main(argv) {
	let opts;
	try {
		opts = parseCliArgs(argv);
	} catch (e) {
		console.error(`check-java-lint: ${e.message}`);
		return 2;
	}
	const update = opts.mode === 'update';
	let res;
	try {
		res = update ? runUpdate(opts.root, opts.reports) : runCheck(opts.root, opts.reports, opts.base);
	} catch (e) {
		console.error(`check-java-lint: ${e.message}`);
		return 2;
	}
	if (res.note) console.log(`check-java-lint: ${res.note}`);
	if (!res.ok) {
		console.error(`check-java-lint failed (${res.errors.length} issue(s)):`);
		for (const e of res.errors) console.error('  ' + e);
		return 1;
	}
	console.log(update
		? `Updated ${BASELINE_REL} (${res.modules} modules)`
		: `check-java-lint passed (${res.modules} modules, base ${res.base})`);
	return 0;
}

if (require.main === module) {
	process.exit(main(process.argv.slice(2)));
}

module.exports = {
	BASELINE_REL,
	parseJavacReport,
	parseCheckstyleReport,
	formatBaseline,
	runCheck,
	runUpdate,
	main,
};
