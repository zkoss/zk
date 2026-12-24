/* check-suppressions.js

        Purpose:
                Count the lint suppressions of each file against a committed baseline, so that no file
                gains one unnoticed and a new eslint-disable names its rules and gives a reason.

        Description:
                config/suppression-baseline.json holds each file's counts: "eslint" (each rule an
                eslint-disable directive names, a directive naming none once, and each rule an
                "eslint" config comment sets to off or warn) and "checkstyle" (each @SuppressWarnings
                value Checkstyle honours, each <suppress> of config/checkstyle/suppressions.xml).
                A count above its entry fails, and one below it too unless the change leaves the file
                untouched and its entry as on the base, and leaves config/checkstyle/checkstyle.xml,
                scripts/check-suppressions.js and scripts/check-comments.js unchanged.
                A changed file may not gain a bare directive over its merge-base version: an
                eslint-disable naming no rule or giving no "-- <reason>", or such a config comment
                giving none. One narrowing the rules of a base bare directive is not a gain.

        Usage:
                node scripts/check-suppressions.js [--root <dir>] [--base <rev>] [--update]
                  --root <dir>  repository to check (default: the checkout holding this script)
                  --base <rev>  base to compare with (default: nearest master or N.N version
                                branch on upstream, else on origin; without one, HEAD, which checks
                                no committed drop or bare directive)
                  --update      rewrite config/suppression-baseline.json from the actual counts; refused
                                while a new bare directive exists
                Exit: 0 = pass · 1 = a count the baseline does not allow, a new bare directive, or
                      --update refused · 2 = usage error, an unresolvable --base, or no merge-base

        History:
                Thu Dec 24 21:22:17 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
'use strict';

const fs = require('fs');
const path = require('path');
const {
	extractComments, listCandidateFiles, gitExec, gitShowOptional, resolveBaseRef, getChanges, isPlainObject,
} = require('./check-comments.js');
// Resolved from eslint, which depends on it: an install need not hoist it.
const { ConfigCommentParser } = require(require.resolve('@eslint/plugin-kit', {
	paths: [path.dirname(require.resolve('eslint/package.json'))],
}));

const KEYS = ['eslint', 'checkstyle'];
const BASELINE_REL = 'config/suppression-baseline.json';
const SUPPRESSIONS_XML_REL = 'config/checkstyle/suppressions.xml';
const CHECKSTYLE_XML_REL = 'config/checkstyle/checkstyle.xml';
// zkcml's Checkstyle runs with zk's configuration too.
const CHECKSTYLE_XML = path.join(__dirname, '..', CHECKSTYLE_XML_REL);
// These decide what counts, so changing one can change the count of an untouched file.
const COUNTING_RELS = [CHECKSTYLE_XML_REL, 'scripts/check-suppressions.js', 'scripts/check-comments.js'];
const SOURCE_EXT_RE = /\.(?:java|ts|js|mjs|cjs)$/;

// A directive comment as ESLint 9 reads it (@eslint/plugin-kit parseDirective).
const JUSTIFICATION_RE = /\s-{2,}\s/;
const LABEL_RE = /^([a-z]+(?:-[a-z]+)*)(?:\s|$)/;
const DISABLE_LABELS = new Set(['eslint-disable', 'eslint-disable-line', 'eslint-disable-next-line']);
const ESLINT_COMMENT_RE = /eslint-disable|\/\*\s*eslint\s/;
// The severities below error that ESLint accepts in an "eslint" config comment.
const LOWERED_SEVERITIES = new Set([0, 1, 'off', 'warn']);
const commentParser = new ConfigCommentParser();

const SUPPRESS_WARNINGS_RE = /@(?:java\.lang\.)?SuppressWarnings\s*\(/y;
const SUPPRESS_ELEMENT_RE = /<suppress(?:-xpath)?(?=[\s/>])/g;
const XML_COMMENT_RE = /<!--[\s\S]*?-->/g;
const BARE_NOTE = 'eslint-disable or eslint config comment without a rule or a "-- <reason>"';

const checkKey = name => name.toLowerCase().replace(/check$/, '');

// One pass can join the text around a match into a new "<!--".
function stripXmlComments(xml) {
	let previous;
	do {
		previous = xml;
		xml = xml.replace(XML_COMMENT_RE, '');
	} while (xml !== previous);
	return xml;
}

let checkNames;

// The names SuppressWarningsHolder matches: a module's name without "Check", or its id.
function honouredCheckNames() {
	if (!checkNames) {
		const xml = stripXmlComments(fs.readFileSync(CHECKSTYLE_XML, 'utf8'));
		checkNames = new Set([
			...Array.from(xml.matchAll(/<module\s+name="([^"]+)"/g), m => checkKey(m[1])),
			...Array.from(xml.matchAll(/<property\s+name="id"\s+value="([^"]+)"/g), m => checkKey(m[1])),
		]);
	}
	return checkNames;
}

function isCheckstyleValue(value) {
	return value === 'all' || value.startsWith('checkstyle:') || honouredCheckNames().has(checkKey(value));
}

// The index after the Java string, text block or char literal opening at i.
function skipJavaLiteral(code, i) {
	const block = code.startsWith('"""', i);
	const quote = code[i];
	let j = i + (block ? 3 : 1);
	while (j < code.length) {
		if (code[j] === '\\') j += 2;
		else if (block ? code.startsWith('"""', j) : code[j] === quote) return j + (block ? 3 : 1);
		else if (!block && code[j] === '\n') return j;
		else j++;
	}
	return j;
}

function suppressWarningsValues(rel, content) {
	const text = content.charCodeAt(0) === 0xFEFF ? content.slice(1) : content;
	// Joined, not built with +=: reading such a rope string char by char made a long file take a minute.
	const parts = [];
	let last = 0;
	for (const c of extractComments(rel, content)) {
		parts.push(text.slice(last, c.pos), c.text.replace(/[^\n]/g, ' '));
		last = c.pos + c.text.length;
	}
	parts.push(text.slice(last));
	const code = parts.join('');

	const values = [];
	for (let i = 0; i < code.length; i++) {
		if (code[i] === '"' || code[i] === "'") {
			i = skipJavaLiteral(code, i) - 1;
			continue;
		}
		if (code[i] !== '@') continue;
		SUPPRESS_WARNINGS_RE.lastIndex = i;
		if (!SUPPRESS_WARNINGS_RE.test(code)) continue;
		let j = SUPPRESS_WARNINGS_RE.lastIndex;
		for (let depth = 1; j < code.length && depth > 0;) {
			if (code[j] === '"') {
				const end = skipJavaLiteral(code, j);
				values.push(code.slice(j + 1, end - 1));
				j = end;
				continue;
			}
			if (code[j] === '(') depth++;
			else if (code[j] === ')') depth--;
			j++;
		}
		i = j - 1;
	}
	return values;
}

function loweredRules(config) {
	const parsed = commentParser.parseJSONLikeConfig(config);
	if (!parsed.ok) return [];
	return Object.keys(parsed.config).filter(rule => {
		const v = parsed.config[rule];
		return LOWERED_SEVERITIES.has(Array.isArray(v) ? v[0] : v);
	});
}

function countEslintDirectives(rel, content, counts, bare) {
	for (const c of extractComments(rel, content)) {
		const value = c.kind === 'L' ? c.text.slice(2) : c.text.slice(2, -2);
		const sep = JUSTIFICATION_RE.exec(value);
		const directive = (sep ? value.slice(0, sep.index) : value).trim();
		const label = LABEL_RE.exec(directive);
		if (!label) continue;
		const rest = directive.slice(label[1].length);
		const reasoned = !!sep && !!value.slice(sep.index + sep[0].length).trim();
		let rules;
		let count;
		let isBare;
		if (label[1] === 'eslint' && c.kind === 'B') {
			rules = loweredRules(rest.trim());
			count = rules.length;
			isBare = count > 0 && !reasoned;
		} else if (DISABLE_LABELS.has(label[1]) && !(c.kind === 'L' && label[1] === 'eslint-disable')) {
			// ESLint ignores a `// eslint-disable`: only the -line and -next-line forms work as line comments.
			rules = rest.split(',').map(r => r.trim()).filter(Boolean);
			count = rules.length || 1;
			isBare = rules.length === 0 || !reasoned;
		} else continue;
		counts.eslint += count;
		if (isBare) bare.push({ line: c.startLine, text: c.text.replace(/\s+/g, ' '), label: label[1], rules });
	}
}

function countSuppressions(rel, content) {
	const counts = { eslint: 0, checkstyle: 0 };
	const bare = [];
	if (rel === SUPPRESSIONS_XML_REL) {
		counts.checkstyle = (stripXmlComments(content).match(SUPPRESS_ELEMENT_RE) || []).length;
	} else if (/\.java$/i.test(rel)) {
		if (content.includes('SuppressWarnings')) {
			counts.checkstyle = suppressWarningsValues(rel, content).filter(isCheckstyleValue).length;
		}
	} else if (ESLINT_COMMENT_RE.test(content)) {
		countEslintDirectives(rel, content, counts, bare);
	}
	return { counts, bare };
}

function isTracked(root, rel) {
	return gitExec(root, ['ls-files', '--', rel]).trim() !== '' && fs.existsSync(path.join(root, rel));
}

// Files with at least one suppression, each with its counts and its bare directives.
function scanRepository(root) {
	const files = listCandidateFiles(root).filter(rel => SOURCE_EXT_RE.test(rel));
	if (isTracked(root, SUPPRESSIONS_XML_REL)) files.push(SUPPRESSIONS_XML_REL);
	const results = {};
	for (const rel of files) {
		const res = countSuppressions(rel, fs.readFileSync(path.join(root, rel), 'utf8'));
		if (KEYS.some(k => res.counts[k] > 0)) results[rel] = res;
	}
	return { filesScanned: files.length, results };
}

function formatBaseline(countsByFile) {
	const lines = [];
	for (const file of Object.keys(countsByFile).sort()) {
		const ordered = {};
		for (const k of KEYS) {
			if (countsByFile[file][k]) ordered[k] = countsByFile[file][k];
		}
		if (Object.keys(ordered).length > 0) lines.push(`  ${JSON.stringify(file)}: ${JSON.stringify(ordered)}`);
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
	for (const [file, counts] of Object.entries(parsed)) {
		if (!isPlainObject(counts)) {
			errors.push(`${label}: invalid entry for "${file}" (must be an object of counts)`);
			continue;
		}
		for (const [key, n] of Object.entries(counts)) {
			if (!KEYS.includes(key) || !Number.isInteger(n) || n < 0) {
				errors.push(`${label}: invalid count for "${file}" ${JSON.stringify(key)}: ${JSON.stringify(n)}`);
			}
		}
	}
	return { baseline: parsed, errors };
}

function updateHint(root) {
	return path.resolve(root) === path.resolve(__dirname, '..')
		? 'npm run check:suppressions -- --update'
		: `node ${path.relative(root, __filename)} --root . --update`;
}

const covers = (old, d) => old.label === d.label
	&& (old.rules.length === 0 || (d.rules.length > 0 && d.rules.every(r => old.rules.includes(r))));

// Identical text pairs first, then a maximum matching: a greedy choice can strand a valid narrowing.
function unmatchedBare(head, base) {
	const free = [...base];
	const changed = head.filter(d => {
		const i = free.findIndex(old => old.text === d.text);
		if (i !== -1) free.splice(i, 1);
		return i === -1;
	});
	// Kuhn's augmenting paths: a taken base directive moves on if its head one can use another.
	const owner = new Map();
	const match = (d, seen) => free.some(old => {
		if (seen.has(old) || !covers(old, d)) return false;
		seen.add(old);
		if (owner.has(old) && !match(owner.get(old), seen)) return false;
		owner.set(old, d);
		return true;
	});
	return changed.filter(d => !match(d, new Set()));
}

// The merge-base with the base, and what the working tree changes since.
function diffFromBase(root, baseArg) {
	let base;
	let note;
	try {
		base = resolveBaseRef(root, baseArg);
	} catch (e) {
		if (baseArg !== undefined) throw e;
		base = 'HEAD';
		note = 'no master or N.N branch to compare with: HEAD is the base, so a committed drop or bare directive is not checked';
	}
	let mergeBase;
	try {
		mergeBase = gitExec(root, ['merge-base', base, 'HEAD']).trim();
	} catch {
		throw new Error(`cannot find merge-base between ${base} and HEAD (the base commit must be fetched; a shallow checkout may lack it)`);
	}
	return { mergeBase, note, ...getChanges(root, mergeBase) };
}

// One error per bare directive a changed file gains over its merge-base version.
function newBareErrors(root, { mergeBase, renames, touched }, results) {
	const errors = [];
	for (const file of Object.keys(results).sort()) {
		const { bare } = results[file];
		if (bare.length === 0 || !touched.has(file)) continue;
		const baseRel = renames.get(file) || file;
		const baseContent = gitShowOptional(root, mergeBase, baseRel);
		const had = baseContent === undefined ? [] : countSuppressions(baseRel, baseContent).bare;
		for (const { line, text } of unmatchedBare(bare, had)) {
			errors.push(`${file}:${line}: new ${BARE_NOTE}: ${text}`);
		}
	}
	if (errors.length > 0) errors.push('Name the rules each of these directives turns off and end it with "-- <reason>"');
	return errors;
}

function runCheck(root, baseArg) {
	const hint = updateHint(root);
	const baselinePath = path.join(root, BASELINE_REL);
	if (!fs.existsSync(baselinePath)) {
		return { ok: false, errors: [`${BASELINE_REL} is missing; run "${hint}" to generate it`] };
	}
	const text = fs.readFileSync(baselinePath, 'utf8');
	const { baseline, errors } = parseBaseline(text);
	if (errors.length > 0) return { ok: false, errors };

	const { filesScanned, results } = scanRepository(root);
	const diff = diffFromBase(root, baseArg);
	const baseText = gitShowOptional(root, diff.mergeBase, BASELINE_REL);
	let baseBaseline;
	if (baseText !== undefined) {
		const parsed = parseBaseline(baseText, `base ${diff.mergeBase.slice(0, 10)}:${BASELINE_REL}`);
		if (parsed.errors.length > 0) return { ok: false, errors: parsed.errors };
		baseBaseline = parsed.baseline;
	}
	const entry = (counts, file, key) => (counts[file] && counts[file][key]) || 0;
	let raised = false;
	let lowered = false;
	const countingChanged = COUNTING_RELS.some(rel => diff.changed.has(rel));
	for (const file of Array.from(new Set([...Object.keys(baseline), ...Object.keys(results)])).sort()) {
		const res = results[file] || { counts: {} };
		// A drop in an untouched file is drift left on the base; a rise is never excused.
		const mayDrop = baseBaseline !== undefined && !countingChanged && !diff.changed.has(file)
			&& KEYS.every(key => entry(baseline, file, key) === entry(baseBaseline, file, key));
		for (const key of KEYS) {
			const actual = res.counts[key] || 0;
			const expected = entry(baseline, file, key);
			if (actual > expected) {
				errors.push(`${file}: ${key} ${actual} is above the baseline ${expected}`);
				raised = true;
			} else if (actual < expected && !mayDrop) {
				errors.push(`${file}: ${key} ${actual} is below the baseline ${expected}`);
				lowered = true;
			}
		}
	}
	if (raised) errors.push(`Remove the new suppression, or record a needed one with "${hint}"`);
	if (lowered) errors.push(`Run "${hint}" to lower ${BASELINE_REL} to the actual counts`);
	if (errors.length === 0 && text.replace(/\r\n/g, '\n') !== formatBaseline(baseline)) {
		errors.push(`${BASELINE_REL} is not canonically formatted; run "${hint}"`);
	}
	errors.push(...newBareErrors(root, diff, results));
	return { ok: errors.length === 0, errors, filesScanned, filesInBaseline: Object.keys(baseline).length, note: diff.note };
}

function runUpdate(root, baseArg) {
	const baselinePath = path.join(root, BASELINE_REL);
	const { results } = scanRepository(root);
	const diff = diffFromBase(root, baseArg);
	const refused = newBareErrors(root, diff, results);
	if (refused.length > 0) return { ok: false, errors: refused, note: diff.note };
	const counts = {};
	for (const [file, res] of Object.entries(results)) counts[file] = res.counts;
	fs.mkdirSync(path.dirname(baselinePath), { recursive: true });
	fs.writeFileSync(baselinePath, formatBaseline(counts), 'utf8');
	return { ok: true, errors: [], filesInBaseline: Object.keys(counts).length, note: diff.note };
}

function parseCliArgs(argv) {
	const opts = { mode: 'check', root: path.resolve(__dirname, '..') };
	for (let i = 0; i < argv.length; i++) {
		const a = argv[i];
		if (a === '--root') {
			if (i + 1 >= argv.length) throw new Error('missing value for --root');
			opts.root = path.resolve(argv[++i]);
		} else if (a === '--base') {
			if (i + 1 >= argv.length) throw new Error('missing value for --base');
			opts.base = argv[++i];
		} else if (a === '--update') {
			opts.mode = 'update';
		} else if (a.startsWith('-')) {
			throw new Error(`unknown option: ${a}`);
		} else {
			throw new Error(`unexpected argument: ${a}`);
		}
	}
	return opts;
}

function main(argv) {
	let opts;
	try {
		opts = parseCliArgs(argv);
	} catch (e) {
		console.error(`check-suppressions: ${e.message}`);
		return 2;
	}
	const update = opts.mode === 'update';
	let res;
	try {
		res = (update ? runUpdate : runCheck)(opts.root, opts.base);
	} catch (e) {
		console.error(`check-suppressions: ${e.message}`);
		return 2;
	}
	if (res.note) console.log(`check-suppressions: ${res.note}`);
	if (!res.ok) {
		console.error(`check-suppressions${update ? ' --update refused' : ' failed'} (${res.errors.length} issue(s)):`);
		for (const e of res.errors) console.error('  ' + e);
		return 1;
	}
	console.log(update
		? `Updated ${BASELINE_REL} (${res.filesInBaseline} files with suppressions)`
		: `check-suppressions passed (${res.filesScanned} files scanned, ${res.filesInBaseline} in baseline)`);
	return 0;
}

if (require.main === module) {
	process.exit(main(process.argv.slice(2)));
}

module.exports = {
	BASELINE_REL,
	countSuppressions,
	formatBaseline,
	runCheck,
	runUpdate,
	main,
};
