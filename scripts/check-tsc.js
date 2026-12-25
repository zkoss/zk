/* check-tsc.js

        Purpose:
                Type-check a repository as tsc --noEmit does, and count the errors noImplicitAny
                would add in each module against a committed baseline, so that no module gains one.

        Description:
                Pass 1 builds the program of <root>/tsconfig.json as it is; any error fails.
                Pass 2 rebuilds it with noImplicitAny and counts the errors in each module (the first
                path segment under the root; a file outside the root or under node_modules is not
                counted) against config/tsc-baseline.json, where a missing module counts 0.
                A count above its entry or the merge-base's fails. One below its entry fails too, unless no
                root of the run changes a tsc input (a script, tsconfig*.json, package.json or
                package-lock.json, untracked ones included) since its merge-base, and the entry is the base
                one: an edit anywhere can move a module's count through types.

        Usage:
                node scripts/check-tsc.js [--root <dir>]... [--update]
                  --root <dir>  repository to check, repeatable, each against its own baseline, in the
                                order given (default: the checkout holding this script, then
                                ../zkcml beside it when that has a tsconfig.json)
                  --update      rewrite config/tsc-baseline.json from the actual counts; refused while
                                pass 1 fails
                The base is the nearest master or N.N version branch on upstream, else on origin,
                else a local master; without one, a drop fails and only the entry bounds a rise.
                Exit: 0 = pass · 1 = a tsc error, a count the baseline does not allow, or --update
                      refused · 2 = usage error

        History:
                Fri Dec 25 16:26:22 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
'use strict';

const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const { gitExec, gitShowOptional, resolveBaseRef, getChanges, isPlainObject } = require('./check-comments.js');

const BASELINE_REL = 'config/tsc-baseline.json';
const TSC_INPUT_RE = /\.(?:ts|tsx|js|mjs|cjs)$|(?:^|\/)(?:tsconfig[^/]*\.json|package(?:-lock)?\.json)$/;

const isError = d => d.category === ts.DiagnosticCategory.Error;

function formatHost(root) {
	return {
		getCanonicalFileName: ts.sys.useCaseSensitiveFileNames ? f => f : f => f.toLowerCase(),
		getCurrentDirectory: () => root,
		getNewLine: () => '\n',
	};
}

function typeCheck(root) {
	const host = formatHost(root);
	const configErrors = [];
	const parsed = ts.getParsedCommandLineOfConfigFile(path.join(root, 'tsconfig.json'), undefined, {
		...ts.sys,
		onUnRecoverableConfigFileDiagnostic: d => configErrors.push(d),
	});
	if (!parsed) return { failed: configErrors, text: ts.formatDiagnostics(configErrors, host) };
	const program = ts.createProgram({
		rootNames: parsed.fileNames,
		options: parsed.options,
		projectReferences: parsed.projectReferences,
		configFileParsingDiagnostics: ts.getConfigFileParsingDiagnostics(parsed),
	});
	const errors = ts.getPreEmitDiagnostics(program).filter(isError);
	if (errors.length > 0) return { failed: errors, text: ts.formatDiagnostics(errors, host) };

	const strict = ts.createProgram({
		rootNames: parsed.fileNames,
		options: { ...parsed.options, noImplicitAny: true },
		projectReferences: parsed.projectReferences,
		oldProgram: program,
	});
	const counts = {};
	const byModule = {};
	const relOf = new Map();
	for (const d of ts.getPreEmitDiagnostics(strict).filter(isError)) {
		if (!d.file) continue;
		const fileName = d.file.fileName;
		if (!relOf.has(fileName)) {
			let real = fileName;
			try {
				real = fs.realpathSync(fileName);
			} catch {
				// A file the program holds but the disk does not keeps its own path.
			}
			const rel = path.relative(root, real);
			const outside = !rel || rel === '..' || rel.startsWith('..' + path.sep) || path.isAbsolute(rel)
				|| rel.split(path.sep).includes('node_modules');
			relOf.set(fileName, outside ? undefined : rel.split(path.sep).join('/'));
		}
		const rel = relOf.get(fileName);
		if (rel === undefined) continue;
		const mod = rel.split('/')[0];
		counts[mod] = (counts[mod] || 0) + 1;
		(byModule[mod] || (byModule[mod] = [])).push({ rel, text: ts.formatDiagnostic(d, host).trimEnd() });
	}
	return { counts, byModule };
}

function formatBaseline(counts) {
	const lines = Object.keys(counts).sort()
		.filter(mod => counts[mod] > 0)
		.map(mod => `  ${JSON.stringify(mod)}: ${counts[mod]}`);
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
	for (const [mod, n] of Object.entries(parsed)) {
		if (!Number.isInteger(n) || n < 0) errors.push(`${label}: invalid count for "${mod}": ${JSON.stringify(n)}`);
	}
	return { baseline: parsed, errors };
}

function updateHint(root) {
	return root === fs.realpathSync(path.join(__dirname, '..'))
		? 'npm run check:tsc -- --root . --update'
		: `node ${path.relative(root, fs.realpathSync(__filename))} --root . --update`;
}

// The merge-base with the base and what the working tree changes since; noBase says why there is none.
function diffFromBase(root) {
	try {
		gitExec(root, ['rev-parse', '--git-dir']);
	} catch (e) {
		return { root, noBase: `git failed in ${root}: ${String(e.stderr || e.message).trim()}` };
	}
	let base;
	try {
		base = resolveBaseRef(root);
	} catch {
		return { root, noBase: `no master or version branch on upstream or origin, nor a local master, in ${root}` };
	}
	let mergeBase;
	try {
		mergeBase = gitExec(root, ['merge-base', base, 'HEAD']).trim();
	} catch (e) {
		const why = String(e.stderr || '').trim();
		return { root, noBase: `no merge-base of ${base} and HEAD in ${root}${why && ': ' + why}` };
	}
	const { touched, changed } = getChanges(root, mergeBase);
	const untracked = gitExec(root, ['ls-files', '--others', '--exclude-standard', '-z']).split('\0');
	const changesInput = [...changed, ...untracked].some(p => TSC_INPUT_RE.test(p));
	return { root, mergeBase, touched: new Set([...touched, ...untracked]), changesInput };
}

const moduleList = (...maps) => Array.from(new Set(maps.flatMap(m => Object.keys(m)))).sort();

function runCheck(rootArg, runRoots = [rootArg]) {
	const root = fs.realpathSync(rootArg);
	const hint = updateHint(root);
	const tsc = typeCheck(root);
	if (tsc.failed) return { ok: false, diagnostics: tsc.text, errors: [`tsc reports ${tsc.failed.length} error(s)`] };

	const baselinePath = path.join(root, BASELINE_REL);
	if (!fs.existsSync(baselinePath)) {
		return { ok: false, errors: [`${BASELINE_REL} is missing; run "${hint}" to generate it`] };
	}
	const text = fs.readFileSync(baselinePath, 'utf8');
	const { baseline, errors } = parseBaseline(text);
	if (errors.length > 0) return { ok: false, errors: [...errors, `Fix it, or run "${hint}" to regenerate it`] };

	const run = runRoots.map(r => diffFromBase(fs.realpathSync(r)));
	const diff = run.find(d => d.root === root);
	const noBase = run.find(d => d.noBase)?.noBase;
	const inputsChanged = run.some(d => d.changesInput);
	let baseBaseline;
	if (diff.mergeBase) {
		const baseText = gitShowOptional(root, diff.mergeBase, BASELINE_REL);
		if (baseText !== undefined) {
			const parsed = parseBaseline(baseText, `base ${diff.mergeBase.slice(0, 10)}:${BASELINE_REL}`);
			if (parsed.errors.length > 0) return { ok: false, errors: parsed.errors };
			baseBaseline = parsed.baseline;
		}
	}
	for (const mod of moduleList(baseline, tsc.counts)) {
		const actual = tsc.counts[mod] || 0;
		const expected = baseline[mod] || 0;
		// The base's entry bounds a rise too, or --update on the branch would let it through.
		const bound = baseBaseline === undefined ? expected : Math.min(expected, baseBaseline[mod] || 0);
		if (actual > bound) {
			const touched = diff.mergeBase ? tsc.byModule[mod].filter(d => diff.touched.has(d.rel)) : [];
			errors.push([`${mod}: noImplicitAny errors ${actual} above the ${bound < expected ? 'merge-base entry' : 'baseline'} ${bound}`, ...touched.map(d => '  ' + d.text)].join('\n'));
		} else if (actual < expected) {
			// Only drift left on the base is excused; a rise never is.
			const drift = !noBase && !inputsChanged && baseBaseline !== undefined && expected === (baseBaseline[mod] || 0);
			if (!drift) {
				const why = noBase ? `; no base found (${noBase}), and --update records the drop` : '';
				errors.push(`${mod}: noImplicitAny errors ${actual} below the baseline ${expected}${why}; run "${hint}"`);
			}
		}
	}
	if (errors.length === 0 && text.replace(/\r\n/g, '\n') !== formatBaseline(baseline)) {
		errors.push(`${BASELINE_REL} is not canonically formatted; run "${hint}"`);
	}
	const summary = moduleList(baseline, tsc.counts).map(mod => `${mod} ${tsc.counts[mod] || 0}/${baseline[mod] || 0}`);
	return { ok: errors.length === 0, errors, summary };
}

function runUpdate(rootArg) {
	const root = fs.realpathSync(rootArg);
	const tsc = typeCheck(root);
	if (tsc.failed) return { ok: false, diagnostics: tsc.text, errors: [`tsc reports ${tsc.failed.length} error(s)`] };
	const baselinePath = path.join(root, BASELINE_REL);
	const old = fs.existsSync(baselinePath) ? parseBaseline(fs.readFileSync(baselinePath, 'utf8')).baseline : {};
	const changes = moduleList(old, tsc.counts)
		.filter(mod => (old[mod] || 0) !== (tsc.counts[mod] || 0))
		.map(mod => `${mod} ${old[mod] || 0} -> ${tsc.counts[mod] || 0}`);
	fs.mkdirSync(path.dirname(baselinePath), { recursive: true });
	fs.writeFileSync(baselinePath, formatBaseline(tsc.counts), 'utf8');
	return { ok: true, errors: [], changes };
}

function parseCliArgs(argv) {
	const opts = { mode: 'check', roots: [] };
	for (let i = 0; i < argv.length; i++) {
		const a = argv[i];
		if (a === '--root') {
			if (i + 1 >= argv.length) throw new Error('missing value for --root');
			opts.roots.push(path.resolve(argv[++i]));
		} else if (a === '--update') {
			opts.mode = 'update';
		} else if (a.startsWith('-')) {
			throw new Error(`unknown option: ${a}`);
		} else {
			throw new Error(`unexpected argument: ${a}`);
		}
	}
	if (opts.roots.length === 0) {
		const zk = path.resolve(__dirname, '..');
		const zkcml = path.resolve(zk, '..', 'zkcml');
		opts.roots.push(zk, ...(fs.existsSync(path.join(zkcml, 'tsconfig.json')) ? [zkcml] : []));
	}
	return opts;
}

function main(argv) {
	let opts;
	try {
		opts = parseCliArgs(argv);
	} catch (e) {
		console.error(`check-tsc: ${e.message}`);
		return 2;
	}
	const update = opts.mode === 'update';
	let failed = false;
	for (const root of opts.roots) {
		const shown = path.relative(process.cwd(), root) || '.';
		let res;
		try {
			res = update ? runUpdate(root) : runCheck(root, opts.roots);
		} catch (e) {
			console.error(`check-tsc: ${shown}: ${e.message}`);
			return 2;
		}
		if (!res.ok) {
			failed = true;
			if (res.diagnostics) console.error(res.diagnostics.trimEnd());
			console.error(`check-tsc${update ? ' --update refused' : ' failed'} for ${shown} (${res.errors.length} issue(s)):`);
			for (const e of res.errors) console.error('  ' + e.replace(/\n/g, '\n  '));
		} else if (update) {
			console.log(`Updated ${BASELINE_REL} for ${shown}: ${res.changes.length > 0 ? res.changes.join(', ') : 'no change'}`);
		} else {
			console.log(`check-tsc passed for ${shown}: ${res.summary.length > 0 ? res.summary.join(', ') : 'no noImplicitAny errors'}`);
		}
	}
	return failed ? 1 : 0;
}

if (require.main === module) {
	process.exit(main(process.argv.slice(2)));
}

module.exports = {
	BASELINE_REL,
	formatBaseline,
	runCheck,
	runUpdate,
	main,
};
