/* check-comments.js

        Purpose:
                Enforce ZK comment hygiene rules across Java, TypeScript, JavaScript, and CSS
                with a whole-repo ratchet baseline and whole-file exemption allowlist.

        Description:
                Check A: a changed file may not gain a violation over its merge-base version.
                Check B: config/comment-baseline.json must equal the actual counts of every file the
                change touches; an untouched file may keep the base's entry.
                Whole-file exemptions live in the "exempt" section of config/comment-baseline.json.

        Usage:
                node scripts/check-comments.js [--root <dir>] [--base <rev>] [--update]
                  --root <dir>  repository to check (default: the checkout holding this script)
                  --base <rev>  base to compare with (default: nearest master or N.N version
                                branch on upstream, else on origin)
                  --update      rewrite config/comment-baseline.json from the actual counts (preserving "exempt")
                Exit: 0 = pass · 1 = violations, or --update refused · 2 = usage error, or no base found

        History:
                Wed Dec 16 11:00:47 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
'use strict';

const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');
const ts = require('typescript');

const RULE_ORDER = ['R1', 'R2', 'R3', 'R4', 'R5', 'R6', 'R7'];
const RULE_SET = new Set(RULE_ORDER);
const MOVABLE_RULES = ['R1', 'R5', 'R6'];
const emptyLineMaps = () => ({ R1: new Map(), R5: new Map(), R6: new Map() });
const RULE_LABELS = {
	R1: 'inline comment spanning 3+ lines',
	R2: 'forbidden section marker or divider line',
	R3: 'forbidden /*package*/ comment',
	R4: 'forbidden empty comment',
	R5: 'forbidden dev leftover or debug output',
	R6: 'commented-out code',
	R7: '@author-only JavaDoc in test2 test',
};

const SOURCE_EXT_RE = /\.(?:java|ts|js|mjs|cjs|css)$/;
const SKIP_PATH_RE = /(?:^|\/)web\/js\/.*\/ext\/|(?:^|\/)(?:build|node_modules|codegen|dist)\/|\.min\.js$/i;
const THIRD_PARTY_HEADER_RE = /@license|Licensed under|Licensed to the|MIT License|Apache License|BSD License|Permission is hereby granted|Borrowed from|Adapted from|Copyright (?:\(c\)|©)\s*(?!.*Potix)[^\n]+/i;
const TICKET_RE = /\b(?:ZK-\d+|Bug\s+\d{5,}|B\d+-ZK-\d+)\b/i;

const BLOCK_DIRECTIVE_RE = /^(?:safe$|eslint-(?:disable|enable)\b|@internal$)/i;
// A directive only when at most one token follows it; more is prose.
const SHORT_DIRECTIVE_RE = /^noinspection\b/i;
const LINE_DIRECTIVE_RE = /^(?:eslint-(?:disable|enable)\b|@ts-(?:ignore|expect-error|nocheck|check)\b|[@#]\s*sourceMappingURL=\S+$)/i;

const PACKAGE_MARKER_RE = /^(?:package(?:[- ]private)?|pkg)$/i;
const EXEMPT_REASON_RE = /^(?:third-party|generated):\s*\S.*$/;

const BASELINE_REL = 'config/comment-baseline.json';
const GIT_MAX_BUFFER = 50 * 1024 * 1024;

function hasOwn(obj, key) {
	return Object.prototype.hasOwnProperty.call(obj, key);
}

function isPlainObject(v) {
	return !!v && typeof v === 'object' && !Array.isArray(v);
}

function stripBom(text) {
	return text.charCodeAt(0) === 0xFEFF ? text.slice(1) : text;
}

function buildLineStarts(text) {
	const starts = [0];
	for (let i = 0; i < text.length; i++) {
		if (text.charCodeAt(i) === 10) starts.push(i + 1);
	}
	return starts;
}

function posToLine(starts, pos) {
	let lo = 0;
	let hi = starts.length - 1;
	while (lo <= hi) {
		const mid = (lo + hi) >> 1;
		if (starts[mid] <= pos) lo = mid + 1;
		else hi = mid - 1;
	}
	return hi + 1;
}

function isOwnLine(text, starts, lineNo, pos) {
	const lineStart = starts[lineNo - 1];
	for (let i = lineStart; i < pos; i++) {
		const c = text.charCodeAt(i);
		if (c !== 32 && c !== 9 && c !== 13) return false;
	}
	return true;
}

function endsOwnLine(text, end) {
	for (let i = end; i < text.length; i++) {
		const c = text.charCodeAt(i);
		if (c === 10) return true;
		if (c !== 32 && c !== 9 && c !== 13) return false;
	}
	return true;
}

function isShortDirective(body) {
	const m = SHORT_DIRECTIVE_RE.exec(body);
	return !!m && body.slice(m[0].length).trim().split(/\s+/).length <= 1;
}

function isBlockDirective(body) {
	return BLOCK_DIRECTIVE_RE.test(body) || isShortDirective(body);
}

function isLineDirective(raw) {
	const body = raw.slice(2).trim();
	return /^\/\/\/\s*</.test(raw) || LINE_DIRECTIVE_RE.test(body) || isShortDirective(body);
}

function isDoc(c) {
	return c.text.startsWith('/**') && c.text !== '/**/' && !c.looseDoc;
}

function isDirective(c) {
	if (c.kind === 'B') return !isDoc(c) && isBlockDirective(blockBody(c));
	return isLineDirective(c.text);
}

function rawBlockBody(c) {
	return c.text.slice(c.text.startsWith('/**') && c.text !== '/**/' ? 3 : 2, -2);
}

function blockBody(c) {
	return rawBlockBody(c).trim();
}

// The header is the first comment before code, lint directives skipped: one block comment, or one run of own-line `//` lines,
// and only when it carries a copyright or licence notice.
function markHeader(comments) {
	let start = 0;
	while (start < comments.length && comments[start].preCode && isDirective(comments[start])) start++;
	const first = comments[start];
	if (!first || !first.preCode) return;
	const header = [first];
	if (first.kind === 'L') {
		for (let k = start + 1; k < comments.length; k++) {
			const c = comments[k];
			if (!c.preCode || c.kind !== 'L' || !c.own || c.startLine !== comments[k - 1].startLine + 1) break;
			header.push(c);
		}
	}
	if (!/copyright|licen[cs]e|\(c\)|©/i.test(header.map(c => c.text).join('\n'))) return;
	for (const c of header) c.header = true;
}

const DOC_OWNER_KINDS = new Set([
	ts.SyntaxKind.FunctionDeclaration, ts.SyntaxKind.ClassDeclaration, ts.SyntaxKind.MethodDeclaration,
	ts.SyntaxKind.Constructor, ts.SyntaxKind.PropertyDeclaration, ts.SyntaxKind.PropertySignature,
	ts.SyntaxKind.MethodSignature, ts.SyntaxKind.GetAccessor, ts.SyntaxKind.SetAccessor,
	ts.SyntaxKind.InterfaceDeclaration, ts.SyntaxKind.TypeAliasDeclaration, ts.SyntaxKind.EnumDeclaration,
	ts.SyntaxKind.EnumMember, ts.SyntaxKind.ModuleDeclaration, ts.SyntaxKind.ExportAssignment,
	ts.SyntaxKind.Parameter, ts.SyntaxKind.PropertyAssignment, ts.SyntaxKind.ShorthandPropertyAssignment,
	ts.SyntaxKind.NamespaceExportDeclaration, ts.SyntaxKind.IndexSignature, ts.SyntaxKind.CallSignature,
	ts.SyntaxKind.ConstructSignature,
]);

function isDocOwner(node) {
	if (DOC_OWNER_KINDS.has(node.kind)) return true;
	if (ts.isVariableStatement(node)) return ts.isSourceFile(node.parent) || ts.isModuleBlock(node.parent);
	if (ts.isImportEqualsDeclaration(node)) return (ts.getModifiers(node) || []).some(m => m.kind === ts.SyntaxKind.ExportKeyword);
	// `zk.foo = …` and `api['foo'] = …` define API members; `x = 2;` does not.
	if (!ts.isExpressionStatement(node)) return false;
	const e = node.expression;
	return ts.isBinaryExpression(e) && e.operatorToken.kind === ts.SyntaxKind.EqualsToken
		&& (ts.isPropertyAccessExpression(e.left) || ts.isElementAccessExpression(e.left));
}

const FUNCTION_LIKE_KINDS = new Set([
	ts.SyntaxKind.FunctionDeclaration, ts.SyntaxKind.FunctionExpression, ts.SyntaxKind.ArrowFunction,
	ts.SyntaxKind.MethodDeclaration, ts.SyntaxKind.Constructor, ts.SyntaxKind.GetAccessor, ts.SyntaxKind.SetAccessor,
	ts.SyntaxKind.ClassStaticBlockDeclaration,
]);

// A class, or a variable or assignment holding a class expression, defines API wherever it sits.
function definesClass(node) {
	if (ts.isClassLike(node)) return true;
	if (ts.isVariableStatement(node)) return node.declarationList.declarations.some(d => !!d.initializer && ts.isClassExpression(d.initializer));
	return ts.isExpressionStatement(node) && ts.isBinaryExpression(node.expression)
		&& node.expression.operatorToken.kind === ts.SyntaxKind.EqualsToken && ts.isClassExpression(node.expression.right);
}

// A class member is a doc owner wherever its class sits.
function inFunctionBody(node) {
	for (let child = node, p = node.parent; p; child = p, p = p.parent) {
		if (ts.isClassLike(p)) return false;
		if (FUNCTION_LIKE_KINDS.has(p.kind) && p.body === child) return true;
	}
	return false;
}

function isJsDocKind(kind) {
	return kind >= ts.SyntaxKind.FirstJSDocNode && kind <= ts.SyntaxKind.LastJSDocNode;
}

function extractTsJsComments(filePath, rawText) {
	const text = stripBom(rawText);
	const kind = /\.ts$/i.test(filePath) ? ts.ScriptKind.TS : ts.ScriptKind.JS;
	const sf = ts.createSourceFile(filePath, text, ts.ScriptTarget.Latest, true, kind);
	const starts = buildLineStarts(text);
	const out = [];
	const attachedDocs = new Set();
	let prevEnd = 0;
	let firstCodePos = -1;
	const firstStmt = sf.statements[0];
	const useStrictEnd = firstStmt
		&& ts.isExpressionStatement(firstStmt)
		&& ts.isStringLiteral(firstStmt.expression)
		&& firstStmt.expression.text === 'use strict'
		? firstStmt.end
		: -1;

	function scanGap(from, to) {
		if (to <= from) return;
		const slice = text.slice(from, to);
		const scanner = ts.createScanner(ts.ScriptTarget.Latest, false, ts.LanguageVariant.Standard, slice);
		for (;;) {
			const tok = scanner.scan();
			if (tok === ts.SyntaxKind.EndOfFileToken) break;
			if (tok === ts.SyntaxKind.SingleLineCommentTrivia || tok === ts.SyntaxKind.MultiLineCommentTrivia) {
				const pos = from + scanner.getTokenPos();
				const end = from + scanner.getTextPos();
				const raw = text.slice(pos, end);
				const startLine = posToLine(starts, pos);
				const endLine = posToLine(starts, end > pos ? end - 1 : pos);
				const isLine = tok === ts.SyntaxKind.SingleLineCommentTrivia;
				const own = isOwnLine(text, starts, startLine, pos) && (isLine || endsOwnLine(text, end));
				out.push({ kind: isLine ? 'L' : 'B', startLine, endLine, text: raw, pos, own, header: false });
			}
		}
	}

	function walk(node) {
		if (isJsDocKind(node.kind)) return;
		if (definesClass(node) || (isDocOwner(node) && !inFunctionBody(node))) {
			for (const doc of node.jsDoc || []) attachedDocs.add(doc.pos);
		}
		const children = node.getChildren(sf);
		if (children.length === 0) {
			if (node.kind === ts.SyntaxKind.EndOfFileToken) {
				scanGap(prevEnd, text.length);
				prevEnd = text.length;
				return;
			}
			const start = node.getStart(sf);
			if (node.end <= start) return;
			if (firstCodePos === -1 && start >= useStrictEnd) firstCodePos = start;
			if (start > prevEnd) scanGap(prevEnd, start);
			if (node.end > prevEnd) prevEnd = node.end;
			return;
		}
		for (const c of children) walk(c);
	}

	walk(sf);
	if (prevEnd < text.length) scanGap(prevEnd, text.length);
	for (const c of out) {
		c.preCode = firstCodePos === -1 || c.pos < firstCodePos;
		c.looseDoc = c.kind === 'B' && !attachedDocs.has(c.pos);
	}
	markHeader(out);
	return out;
}

function isJavaTextBlockOpen(text, i) {
	if (text[i] !== '"' || text[i + 1] !== '"' || text[i + 2] !== '"') return false;
	let j = i + 3;
	while (j < text.length && (text[j] === ' ' || text[j] === '\t' || text[j] === '\f')) j++;
	return text[j] === '\n' || text[j] === '\r';
}

const JAVA_PARENS = String.raw`\((?:[^()]|\([^()]*\))*\)`;
const JAVA_TYPE_DECL_RE = /\b(class|interface|enum|record)\s+[A-Za-z_$]/;
const JAVA_ANONYMOUS_CLASS_RE = new RegExp(String.raw`\bnew\s+[\w$.]+\s*(?:<[^;]*>)?\s*${JAVA_PARENS}\s*$`);
const JAVA_ENUM_CONSTANT_RE = new RegExp(String.raw`^[\s,]*(?:@[\w$.]+(?:${JAVA_PARENS})?\s*)*[A-Za-z_$][\w$]*\s*(?:${JAVA_PARENS})?\s*$`);

// What a `{` opens, from the code since the previous `;`, `{` or `}`: a type body, whose members a /** documents, or a block.
function javaBraceKind(head, outer) {
	const m = JAVA_TYPE_DECL_RE.exec(head);
	if (m) return { kind: m[1] === 'enum' ? 'enum' : 'type', constants: true };
	if (JAVA_ANONYMOUS_CLASS_RE.test(head) || (outer && outer.kind === 'enum' && outer.constants && JAVA_ENUM_CONSTANT_RE.test(head))) {
		return { kind: 'type' };
	}
	return { kind: 'block' };
}

function extractJavaComments(rawText) {
	const text = stripBom(rawText);
	const starts = buildLineStarts(text);
	const out = [];
	const len = text.length;
	let i = 0;
	let codeSeen = false;
	const braces = [];
	let head = '';

	while (i < len) {
		const c = text[i];
		if (c === ' ' || c === '\t' || c === '\r' || c === '\n' || c === '\f') {
			head += ' ';
			i++;
			continue;
		}
		if (isJavaTextBlockOpen(text, i)) {
			codeSeen = true;
			head += '""';
			i += 3;
			while (i < len && text[i] !== '\n' && text[i] !== '\r') i++;
			while (i < len) {
				if (text[i] === '\\') {
					i += 2;
					continue;
				}
				if (text[i] === '"' && text[i + 1] === '"' && text[i + 2] === '"') {
					i += 3;
					break;
				}
				i++;
			}
			continue;
		}
		if (c === '"' || c === "'") {
			codeSeen = true;
			head += '""';
			const q = c;
			i++;
			while (i < len && text[i] !== q) {
				if (text[i] === '\\') i += 2;
				else if (text[i] === '\n') {
					i++;
					break;
				} else i++;
			}
			if (i < len && text[i] === q) i++;
			continue;
		}
		if (c === '/' && text[i + 1] === '*') {
			const pos = i;
			const close = text.indexOf('*/', i + 2);
			const end = close === -1 ? len : close + 2;
			const raw = text.slice(pos, end);
			const startLine = posToLine(starts, pos);
			const endLine = posToLine(starts, end > pos ? end - 1 : pos);
			const own = isOwnLine(text, starts, startLine, pos) && endsOwnLine(text, end);
			const looseDoc = braces.length > 0 && braces[braces.length - 1].kind === 'block';
			out.push({ kind: 'B', startLine, endLine, text: raw, pos, own, preCode: !codeSeen, header: false, looseDoc });
			i = end;
			continue;
		}
		if (c === '/' && text[i + 1] === '/') {
			const pos = i;
			let end = text.indexOf('\n', i + 2);
			if (end === -1) end = len;
			const rawEnd = end > pos && text[end - 1] === '\r' ? end - 1 : end;
			const raw = text.slice(pos, rawEnd);
			const startLine = posToLine(starts, pos);
			const own = isOwnLine(text, starts, startLine, pos);
			out.push({ kind: 'L', startLine, endLine: startLine, text: raw, pos, own, preCode: !codeSeen, header: false });
			i = end;
			continue;
		}
		codeSeen = true;
		if (c === '{') {
			braces.push(javaBraceKind(head, braces[braces.length - 1]));
			head = '';
		} else if (c === '}') {
			braces.pop();
			head = '';
		} else if (c === ';') {
			const top = braces[braces.length - 1];
			if (top && top.kind === 'enum') top.constants = false;
			head = '';
		} else {
			head += c;
		}
		i++;
	}
	markHeader(out);
	return out;
}

function extractCssComments(rawText) {
	const text = stripBom(rawText);
	const starts = buildLineStarts(text);
	const out = [];
	const len = text.length;
	let i = 0;
	let codeSeen = false;

	while (i < len) {
		const c = text[i];
		if (c === ' ' || c === '\t' || c === '\r' || c === '\n' || c === '\f') {
			i++;
			continue;
		}
		if (c === '"' || c === "'") {
			codeSeen = true;
			const q = c;
			i++;
			while (i < len && text[i] !== q) {
				if (text[i] === '\\') i += 2;
				else if (text[i] === '\n') {
					i++;
					break;
				} else i++;
			}
			if (i < len && text[i] === q) i++;
			continue;
		}
		if (c === '/' && text[i + 1] === '*') {
			const pos = i;
			const close = text.indexOf('*/', i + 2);
			const end = close === -1 ? len : close + 2;
			const raw = text.slice(pos, end);
			const startLine = posToLine(starts, pos);
			const endLine = posToLine(starts, end > pos ? end - 1 : pos);
			const own = isOwnLine(text, starts, startLine, pos) && endsOwnLine(text, end);
			out.push({ kind: 'B', startLine, endLine, text: raw, pos, own, preCode: !codeSeen, header: false, looseDoc: true });
			i = end;
			continue;
		}
		codeSeen = true;
		i++;
	}
	markHeader(out);
	return out;
}

function extractComments(filePath, content) {
	if (/\.java$/i.test(filePath)) return extractJavaComments(content);
	if (/\.css$/i.test(filePath)) return extractCssComments(content);
	return extractTsJsComments(filePath, content);
}

function isThirdPartyHeader(comments) {
	let head = '';
	for (const c of comments) {
		if (!c.preCode) break;
		head += c.text + '\n';
	}
	return THIRD_PARTY_HEADER_RE.test(head);
}

function isBalancedCallChain(expr) {
	// Checks that a call statement has balanced parentheses and no stray prose words between calls.
	let i = 0;
	const len = expr.length;
	const skipWs = () => {
		while (i < len && (expr[i] === ' ' || expr[i] === '\t')) i++;
	};
	const skipBalanced = (open, close) => {
		if (expr[i] !== open) return false;
		let depth = 0;
		let quote = '';
		while (i < len) {
			const ch = expr[i];
			if (quote) {
				if (ch === '\\') i += 2;
				else {
					if (ch === quote) quote = '';
					i++;
				}
				continue;
			}
			if (ch === '"' || ch === "'" || ch === '`') {
				quote = ch;
				i++;
				continue;
			}
			if (ch === open) depth++;
			else if (ch === close) {
				depth--;
				i++;
				if (depth === 0) return true;
				continue;
			}
			i++;
		}
		return false;
	};

	if (expr.startsWith('new ') || expr.startsWith('new\t')) {
		i += 3;
		skipWs();
	}
	if (expr[i] === '(') {
		if (!skipBalanced('(', ')')) return false;
	} else {
		if (expr[i] === '.') i++;
		const idMatch = /^[A-Za-z_$][\w$]*/.exec(expr.slice(i));
		if (!idMatch) return false;
		i += idMatch[0].length;
	}

	let sawCall = false;
	while (i < len) {
		if (expr[i] === '.') {
			i++;
			const idMatch = /^[A-Za-z_$][\w$]*/.exec(expr.slice(i));
			if (!idMatch) return false;
			i += idMatch[0].length;
		} else if (expr[i] === '(') {
			if (!skipBalanced('(', ')')) return false;
			sawCall = true;
		} else if (expr[i] === '[') {
			if (!skipBalanced('[', ']')) return false;
		} else if (expr[i] === '!' || expr[i] === '?') {
			i++;
		} else {
			break;
		}
	}
	skipWs();
	return sawCall && i === len;
}

function isCommentedOutCode(body) {
	const s = body.trim();
	if (/^@?[}\])][}\]);,]*$/.test(s)) return true;
	if (!/[;{}]\s*$/.test(s)) return false;
	if (/[\u4e00-\u9fff]/.test(s)) return false;
	if (TICKET_RE.test(s)) return false;
	if (/^(?:TODO|FIXME|NOTE|XXX|HACK)\b/i.test(s)) return false;
	if (/^(?:\d+[.)]|[-*+>])\s/.test(s)) return false;
	if (/->/.test(s) && !/^(?:const|let|var|return|this\.|[A-Za-z_$][\w$]*\s*=)/.test(s)) return false;

	if (/^(?:}\s*)?(?:else\s+)?(?:if|for|while|switch|catch)\s*\(.+\)\s*\{\s*$/.test(s)) return true;
	if (/^(?:}\s*)?(?:else|try|finally)\s*\{\s*$/.test(s)) return true;
	if (/^if\s*\([^)]+\)\s*(?:return|throw|break|continue|[A-Za-z_$][\w$.]*\s*(?:\(|[+\-*/]?=)).*;\s*$/.test(s)) return true;

	if (/^(?:return|throw|assert|delete)\s+.+;\s*$/.test(s)) {
		if (/^return\s+[^()=]+,\s+[a-z]+\s+[a-z]+/.test(s)) return false;
		return true;
	}
	if (/^(?:const|let|var|final|private|protected|public|static|synchronized|volatile|transient|override)\s+[\w$<>,[\]\s?!|]+\s*=\s*.+;\s*$/.test(s)) return true;
	if (/^(?:public|protected|private|static|final|abstract|synchronized|async)\s+[\w$<>,[\]\s?]+\s+\w+\s*\([^)]*\)\s*(?:throws\s+[\w,\s]+)?[{;]\s*$/.test(s)) return true;
	if (/^(?:function|class|interface)\s+[A-Za-z_$][\w$]*[^{]*\{\s*$/.test(s)) return true;
	if (/^(?:int|long|boolean|double|float|char|byte|short|String|Object|[A-Z][A-Za-z0-9_$]*(?:<[^>]+>)?(?:\[\])*)\s+[a-z_$][\w$]*\s*=\s*.+;\s*$/.test(s)) return true;
	if (/^(?:this\.|super\.)?[A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*|\[[^\]]*\])*\s*[+\-*/%&|^]?=\s*.+;\s*$/.test(s)) return true;
	if (/^(?:this\.|super\.)?[A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*\([^)]*function\s*\([^)]*\)\s*\{\s*$/.test(s)) return true;
	if (/^\(?function\s*\([^)]*\)\s*\{\s*$/.test(s) || /^\}\s*\)\s*\([^)]*\)\s*;\s*$/.test(s)) return true;
	if (/^(?:[A-Za-z_$][\w$.]*\s*(?:\+\+|--)|(?:\+\+|--)\s*[A-Za-z_$][\w$.]*)\s*;\s*$/.test(s)) return true;

	if (/;\s*$/.test(s)) {
		const stmt = s.replace(/;\s*$/, '');
		if (isBalancedCallChain(stmt)) return true;
	}
	return false;
}

// A declaration (`prop: value;`, no space before the colon), or a rule's selector line, alone or with its body.
function isCommentedOutCss(line) {
	return /^-{0,2}[a-z][a-z0-9-]*:\s*[^;\s][^;]*;$/.test(line)
		|| /^[.#@:*[a-z&>~+][^{};]*\{(?:[^{}]*:[^{}]*)?\}?$/.test(line);
}

function isDevLeftover(body) {
	if (/^(?:test|temp|tmp|debug)\s*[.,;:!?]*$/i.test(body)) return true;
	if (/^debugger\s*;?$/.test(body)) return true;
	const m = /^(?:console\.\w+\s*\(|console\[[^\]]*\]\s*\(|window\.console\.\w+\s*\(|zk\.log\s*\(|System\.(?:out|err)\.\w+\s*\(|[\w$.]+\.printStackTrace\s*\(|alert\s*\()/.exec(body);
	if (!m) return false;
	// The call must end the comment (`;` and a trailing `//` note aside), or stay open for the next line.
	let depth = 1;
	for (let i = m[0].length; i < body.length; i++) {
		if (body[i] === '(') depth++;
		else if (body[i] === ')' && --depth === 0) return /^\s*;?\s*(?:\/\/.*)?$/.test(body.slice(i + 1));
	}
	return true;
}

function isLineSectionMarker(body) {
	return /^-{2,}.*-{2,}\s*(?:\/\/?)?$/.test(body)
		|| /^\w+\s*\/\/$/.test(body)
		|| body === 'super'
		|| /^#(?:end)?region\b/.test(body)
		|| /^[-=─━═*#~_]{3,}\s*$/.test(body)
		|| /^\/{2,}\s*$/.test(body)
		|| /^[-=─━═*#~_]{3,}\s+\S/.test(body)
		|| /^#{2,}.*#{2,}\s*$/.test(body)
		|| /^(?:[·•]\s*){3,}$/.test(body);
}

// A bare `//` with a non-empty `//` line right above and below it in its run separates paragraphs.
function isParagraphBreak(comments, i) {
	const c = comments[i];
	const isText = (n, line) => !!n && n.kind === 'L' && n.own && !n.header && n.startLine === line
		&& !isLineDirective(n.text) && !isEmptyBody(n.text.slice(2).trim());
	return c.own && isText(comments[i - 1], c.startLine - 1) && isText(comments[i + 1], c.startLine + 1);
}

// A divider (`-----`) or a heading between dividers (`--- Getters ---`), nothing else.
function isDividerBody(body) {
	return /^[-=─━═*#~_]{3,}(?:.*[-=─━═*#~_]{3,})?$/.test(body) || /^(?:[·•]\s*){3,}$/.test(body);
}

function isEmptyBody(body) {
	return /^[.,;:!?\-–—…·•\s\u200B-\u200D\u2060\uFEFF]*$/.test(body);
}

// A comment's lines without comment markers, for matching an edited run to its base run.
function normalizeLine(l) {
	return l.trim().replace(/^\/\*+\/$/, '').replace(/\*+\/$/, '').replace(/^(?:\/\/+|\/\*+|\*+)/, '').trim().replace(/\s+/g, ' ');
}

function commentLines(c) {
	return c.text.split(/\r?\n/).map(normalizeLine).filter(m => !isEmptyBody(m));
}

function snippetOf(text) {
	const first = text.split(/\r?\n/)[0].trim();
	return first.length > 90 ? first.slice(0, 87) + '...' : first;
}

function analyzeFile(filePath, content, ownCode = false) {
	const comments = extractComments(filePath, content);
	if (!ownCode && isThirdPartyHeader(comments)) {
		return { thirdParty: true, violations: [], counts: {}, lines: emptyLineMaps() };
	}

	const isTest2 = /\/src\/test\/java\/(?:.*\/)?test2\//.test(filePath) && filePath.endsWith('Test.java');
	const isCode = /\.css$/i.test(filePath) ? l => isCommentedOutCode(l) || isCommentedOutCss(l) : isCommentedOutCode;
	const violations = [];
	const counts = {};
	const lines = emptyLineMaps();
	const addLines = (rule, list) => {
		const map = lines[rule];
		for (const m of list) {
			if (m) map.set(m, (map.get(m) || 0) + 1);
		}
	};
	const addHit = (rule, line, text, keyText = text, normText = keyText) => {
		const key = `${rule} ${keyText.split(/\r?\n/)[0].trim().replace(/\s+/g, ' ')}`;
		const norm = normalizeLine(normText.split(/\r?\n/)[0]);
		violations.push({ rule, line, text: snippetOf(text), key, norm });
		counts[rule] = (counts[rule] || 0) + 1;
		if (rule === 'R5' || rule === 'R6') addLines(rule, [norm]);
	};

	// A run is adjacent own-line comments; one R1 when its lines span 3 or more.
	let run = [];
	const flushRun = () => {
		if (run.length > 0) {
			const span = run[run.length - 1].endLine - run[0].startLine + 1;
			if (span >= 3) {
				const first = run[0].text.split(/\r?\n/)[0];
				const runLines = run.flatMap(commentLines);
				addLines('R1', runLines);
				addHit('R1', run[0].startLine, `${first} (${span} lines)`, first);
				Object.assign(violations[violations.length - 1], { members: new Set(runLines), span });
			}
		}
		run = [];
	};
	const addToRun = c => {
		if (c.own && run.length > 0 && c.startLine === run[run.length - 1].endLine + 1) {
			run.push(c);
			return;
		}
		flushRun();
		run.push(c);
		if (!c.own) flushRun();
	};

	for (const [i, c] of comments.entries()) {
		if (c.header) continue;
		const raw = c.text;
		if (c.kind === 'B') {
			if (isDoc(c)) {
				flushRun();
				const bodyLines = raw.slice(3, -2)
					.split(/\r?\n/)
					.map((l, idx) => (idx > 0 ? l.replace(/^\s*\*(?!\*)\s?/, '') : l).trim())
					.filter(Boolean);
				if (bodyLines.length === 1 && isDividerBody(bodyLines[0])) {
					addHit('R2', c.startLine, raw);
				} else if (bodyLines.every(l => isEmptyBody(l) || /^\*+$/.test(l))) {
					addHit('R4', c.startLine, raw);
				} else if (bodyLines.length === 1 && PACKAGE_MARKER_RE.test(bodyLines[0])) {
					addHit('R3', c.startLine, raw);
				} else if (isTest2 && bodyLines.every(l => /^@author\b/.test(l))) {
					addHit('R7', c.startLine, raw);
				}
				continue;
			}
			const body = blockBody(c);
			const directive = isBlockDirective(body);
			if (directive) {
				flushRun();
			} else if (PACKAGE_MARKER_RE.test(body)) {
				flushRun();
				addHit('R3', c.startLine, raw);
				continue;
			} else if (/^[-=─━═*#~_]{3,}/.test(body) || /^(?:[·•]\s*){3,}$/.test(body)) {
				flushRun();
				addHit('R2', c.startLine, raw);
				continue;
			} else if (raw === '/**/' || body.split(/\r?\n/).every(l => isEmptyBody(l.replace(/^\s*\*\s?/, '').trim()))) {
				flushRun();
				addHit('R4', c.startLine, raw);
				continue;
			} else {
				addToRun(c);
				if (c.endLine === c.startLine && isDevLeftover(body)) {
					addHit('R5', c.startLine, raw);
					continue;
				}
			}
			// A directive's first line is the directive; the lines after it are still checked.
			const rawLines = raw.split(/\r?\n/);
			let skipDirectiveLine = directive;
			rawBlockBody(c).split(/\r?\n/).forEach((l, idx) => {
				const line = (idx > 0 ? l.replace(/^\s*\*?\s?/, '') : l.replace(/^\*+/, '')).trim();
				if (!line) return;
				if (skipDirectiveLine) {
					skipDirectiveLine = false;
					return;
				}
				if (isCode(line)) addHit('R6', c.startLine + idx, line, line, rawLines[idx]);
			});
			continue;
		}

		const body = raw.slice(2).trim();
		if (isLineDirective(raw)) {
			flushRun();
			continue;
		}
		addToRun(c);

		if (isLineSectionMarker(body)) {
			addHit('R2', c.startLine, raw);
			continue;
		}
		if (isEmptyBody(body) && !isParagraphBreak(comments, i)) {
			addHit('R4', c.startLine, raw);
			continue;
		}
		if (isDevLeftover(body)) {
			addHit('R5', c.startLine, raw);
			continue;
		}
		if (isCommentedOutCode(body)) {
			addHit('R6', c.startLine, raw);
		}
	}
	flushRun();

	return { thirdParty: false, violations, counts, lines };
}

function parseBaselineFile(rawText, label, { checkBaseline = true } = {}) {
	let parsed;
	try {
		parsed = JSON.parse(rawText);
	} catch (e) {
		return { okJson: false, exempt: {}, baseline: {}, errors: [`${label} is not valid JSON: ${e.message}`] };
	}
	if (!isPlainObject(parsed)) {
		return { okJson: false, exempt: {}, baseline: {}, errors: [`${label} must be a JSON object`] };
	}

	const errors = [];
	const exempt = {};
	const baseline = {};

	for (const key of Object.keys(parsed)) {
		if (key !== 'exempt' && key !== 'baseline') {
			errors.push(`${label}: unknown top-level key "${key}" (allowed: "exempt", "baseline")`);
		}
	}

	if (hasOwn(parsed, 'exempt')) {
		if (!isPlainObject(parsed.exempt)) {
			errors.push(`${label}: "exempt" must be a JSON object`);
		} else {
			for (const [file, reason] of Object.entries(parsed.exempt)) {
				if (!file || file !== file.trim()) {
					errors.push(`${label}: invalid exempt path ${JSON.stringify(file)}`);
					continue;
				}
				if (typeof reason !== 'string' || reason !== reason.trim() || !EXEMPT_REASON_RE.test(reason)) {
					errors.push(`${label}: invalid exemption for "${file}" (must be "third-party: <library>" or "generated: <tool>")`);
					continue;
				}
				exempt[file] = reason;
			}
		}
	}

	if (checkBaseline && hasOwn(parsed, 'baseline')) {
		if (!isPlainObject(parsed.baseline)) {
			errors.push(`${label}: "baseline" must be a JSON object`);
		} else {
			for (const [file, counts] of Object.entries(parsed.baseline)) {
				if (!isPlainObject(counts)) {
					errors.push(`${label}: invalid baseline entry for "${file}" (must be an object of rule counts)`);
					continue;
				}
				const validCounts = {};
				let entryOk = true;
				for (const [rule, count] of Object.entries(counts)) {
					if (!RULE_SET.has(rule) || !Number.isInteger(count) || count < 0) {
						errors.push(`${label}: invalid baseline count for "${file}" ${JSON.stringify(rule)}: ${JSON.stringify(count)}`);
						entryOk = false;
						continue;
					}
					validCounts[rule] = count;
				}
				if (entryOk) baseline[file] = validCounts;
			}
		}
	}

	return { okJson: true, exempt, baseline, errors };
}

function sameExempt(a, b) {
	const keysA = Object.keys(a);
	if (keysA.length !== Object.keys(b).length) return false;
	return keysA.every(k => hasOwn(b, k) && a[k] === b[k]);
}

function formatBaseline(countsByFile, exemptMap = {}) {
	const exemptFiles = Object.keys(exemptMap).sort();
	const exemptBlock = exemptFiles.length === 0
		? '{}'
		: `{\n${exemptFiles.map((file, idx) => {
			const comma = idx < exemptFiles.length - 1 ? ',' : '';
			return `    ${JSON.stringify(file)}: ${JSON.stringify(exemptMap[file])}${comma}`;
		}).join('\n')}\n  }`;

	const baselineEntries = [];
	for (const file of Object.keys(countsByFile).sort()) {
		const counts = countsByFile[file];
		const ordered = {};
		for (const r of RULE_ORDER) {
			if (counts && counts[r]) ordered[r] = counts[r];
		}
		if (Object.keys(ordered).length > 0) baselineEntries.push([file, ordered]);
	}
	const baselineBlock = baselineEntries.length === 0
		? '{}'
		: `{\n${baselineEntries.map(([file, ordered], idx) => {
			const comma = idx < baselineEntries.length - 1 ? ',' : '';
			return `    ${JSON.stringify(file)}: ${JSON.stringify(ordered)}${comma}`;
		}).join('\n')}\n  }`;

	return `{\n  "exempt": ${exemptBlock},\n  "baseline": ${baselineBlock}\n}\n`;
}

function gitExec(root, args) {
	return execFileSync('git', ['-C', root, ...args], {
		encoding: 'utf8',
		maxBuffer: GIT_MAX_BUFFER,
		stdio: ['ignore', 'pipe', 'pipe'],
		env: { ...process.env, LC_ALL: 'C', LANG: 'C' },
	});
}

function gitRefExists(root, ref) {
	try {
		gitExec(root, ['rev-parse', '--verify', '--quiet', `${ref}^{commit}`]);
		return true;
	} catch {
		return false;
	}
}

function gitShowOptional(root, ref, relPath) {
	try {
		gitExec(root, ['cat-file', '-e', `${ref}:${relPath}`]);
	} catch {
		return undefined;
	}
	return gitExec(root, ['show', `${ref}:${relPath}`]);
}

function resolveBaseRef(root, baseArg) {
	if (baseArg) {
		const isBareBranch = !/[/~^:]/.test(baseArg)
			&& baseArg !== 'HEAD'
			&& !/^[0-9a-f]{7,40}$/i.test(baseArg);
		if (isBareBranch) {
			for (const candidate of [`upstream/${baseArg}`, `origin/${baseArg}`, baseArg]) {
				if (gitRefExists(root, candidate)) return candidate;
			}
		} else if (gitRefExists(root, baseArg)) {
			return baseArg;
		}
		throw new Error(`cannot resolve base ref "${baseArg}" in ${root}`);
	}

	for (const remote of ['upstream', 'origin']) {
		try {
			const masterRef = `refs/remotes/${remote}/master`;
			const refs = gitExec(root, ['for-each-ref', '--format=%(refname)', `refs/remotes/${remote}/`])
				.split('\n')
				.filter(r => new RegExp(`^refs/remotes/${remote}/(master|[0-9]+(\\.[0-9]+)+)$`).test(r))
				.sort((a, b) => {
					if (a === masterRef) return -1;
					if (b === masterRef) return 1;
					return a < b ? -1 : a > b ? 1 : 0;
				});
			if (refs.length > 0) {
				let bestRef;
				let bestCount = Infinity;
				for (const ref of refs) {
					const count = Number(gitExec(root, ['rev-list', '--count', 'HEAD', '--not', ref]).trim());
					if (count < bestCount) {
						bestCount = count;
						bestRef = ref;
					}
				}
				if (bestRef) return bestRef;
			}
		} catch {
			// Fall through to branch-name defaults.
		}
	}

	for (const candidate of ['upstream/master', 'origin/master', 'master']) {
		if (gitRefExists(root, candidate)) return candidate;
	}
	throw new Error(`cannot determine base ref in ${root}; pass --base <ref>`);
}

function listCandidateFiles(root) {
	const raw = gitExec(root, [
		'-c', 'core.quotePath=false',
		'ls-files', '-z', '--cached',
		'--', '*.java', '*.ts', '*.js', '*.mjs', '*.cjs', '*.css',
	]);
	const seen = new Set();
	const files = [];
	for (const rel of raw.split('\0')) {
		if (!rel || seen.has(rel)) continue;
		seen.add(rel);
		if (SKIP_PATH_RE.test(rel)) continue;
		const full = path.join(root, rel);
		if (!fs.existsSync(full) || !fs.statSync(full).isFile()) continue;
		files.push(rel);
	}
	files.sort();
	return files;
}

// touched: paths Check A limits; changed: also the deleted and renamed-from paths Check B pins to actual.
function getChanges(root, mergeBase) {
	const renames = new Map();
	const touched = new Set();
	const changed = new Set();
	const raw = gitExec(root, ['-c', 'core.quotePath=false', 'diff', '-z', '-M', '--name-status', mergeBase]);
	const parts = raw.split('\0');
	for (let i = 0; i < parts.length;) {
		const status = parts[i++];
		if (!status) break;
		if (status.startsWith('R')) {
			const oldPath = parts[i++];
			const newPath = parts[i++];
			touched.add(newPath);
			changed.add(newPath);
			renames.set(newPath, oldPath);
			changed.add(oldPath);
		} else {
			const p = parts[i++];
			if (/^[AMT]/.test(status)) touched.add(p);
			if (/^[AMTD]/.test(status)) changed.add(p);
		}
	}
	return { renames, touched, changed };
}

function scanRepository(root) {
	const files = listCandidateFiles(root);
	const results = new Map();
	for (const rel of files) {
		const content = fs.readFileSync(path.join(root, rel), 'utf8');
		results.set(rel, analyzeFile(rel, content));
	}
	return results;
}

function validateExemptEntries(root, exemptMap, scanResults, label) {
	const issues = [];
	for (const file of Object.keys(exemptMap).sort()) {
		const add = message => issues.push({ file, message: `${label}: ${message}` });
		const res = scanResults.get(file);
		if (!res) {
			add(`stale exemption "${file}" is not a checked file`);
			continue;
		}
		const counts = res.thirdParty ? analyzeFile(file, fs.readFileSync(path.join(root, file), 'utf8'), true).counts : res.counts;
		if (Object.keys(counts).length === 0) {
			add(`stale exemption "${file}" (no comment violations left)`);
		}
	}
	return issues;
}

function buildCounts(scanResults, exemptMap) {
	const out = {};
	for (const [rel, res] of scanResults) {
		if (res.thirdParty) continue;
		if (hasOwn(exemptMap, rel)) continue;
		if (Object.keys(res.counts).length === 0) continue;
		const ordered = {};
		for (const r of RULE_ORDER) {
			if (res.counts[r]) ordered[r] = res.counts[r];
		}
		out[rel] = ordered;
	}
	return out;
}

function runUpdate(root) {
	const baselinePath = path.join(root, BASELINE_REL);
	let exempt = {};
	if (fs.existsSync(baselinePath)) {
		const parsed = parseBaselineFile(fs.readFileSync(baselinePath, 'utf8'), BASELINE_REL, { checkBaseline: false });
		if (!parsed.okJson || parsed.errors.length > 0) {
			return { ok: false, errors: parsed.errors, warnings: [] };
		}
		exempt = parsed.exempt;
	}
	const scanResults = scanRepository(root);
	const warnings = validateExemptEntries(root, exempt, scanResults, BASELINE_REL).map(i => i.message);
	const counts = buildCounts(scanResults, exempt);
	fs.mkdirSync(path.dirname(baselinePath), { recursive: true });
	fs.writeFileSync(baselinePath, formatBaseline(counts, exempt), 'utf8');
	return {
		ok: true,
		errors: [],
		warnings,
		filesWithHits: Object.keys(counts).length,
	};
}

function sameEntry(a, b) {
	for (const r of new Set([...Object.keys(a), ...Object.keys(b)])) {
		if ((a[r] || 0) !== (b[r] || 0)) return false;
	}
	return true;
}

function dropEmpty(countsByFile) {
	const out = {};
	for (const [file, counts] of Object.entries(countsByFile)) {
		if (Object.values(counts).some(Boolean)) out[file] = counts;
	}
	return out;
}

// An edited run is still its base run when it is no longer and keeps at least half its lines from it.
function isSameRun(run, baseRun) {
	if (run.members.size === 0) return baseRun.members.size === 0 && run.span <= baseRun.span && run.key === baseRun.key;
	const shared = [...run.members].filter(m => baseRun.members.has(m)).length;
	return run.span <= baseRun.span && shared > 0 && shared * 2 >= run.members.size;
}

// Lines the file has more often than its base are new unless the pool of lines removed elsewhere covers them (code moved).
function coverLines(lines, need, pool) {
	if (lines.length === 0 || lines.some(m => !m || (need.get(m) || 0) > (pool.get(m) || 0))) return false;
	for (const m of lines) {
		const n = need.get(m) || 0;
		if (n === 0) continue;
		pool.set(m, pool.get(m) - n);
		need.set(m, 0);
	}
	return true;
}

// Comment lines this change removes from its own-code source files, each usable once by a file it adds them to.
function removedCommentLines(root, mergeBase, changes, scanResults, baseExempt) {
	const pool = emptyLineMaps();
	const renamedFrom = new Set(changes.renames.values());
	for (const rel of changes.changed) {
		if (renamedFrom.has(rel)) continue;
		const baseRel = changes.renames.get(rel) || rel;
		if (!SOURCE_EXT_RE.test(baseRel) || SKIP_PATH_RE.test(baseRel) || hasOwn(baseExempt, baseRel)) continue;
		const work = scanResults.get(rel);
		if (work && work.thirdParty) continue;
		const baseContent = gitShowOptional(root, mergeBase, baseRel);
		if (baseContent === undefined) continue;
		const baseRes = analyzeFile(baseRel, baseContent);
		if (baseRes.thirdParty) continue;
		for (const rule of MOVABLE_RULES) {
			for (const [m, n] of baseRes.lines[rule]) {
				const d = n - (work ? work.lines[rule].get(m) || 0 : 0);
				if (d > 0) pool[rule].set(m, (pool[rule].get(m) || 0) + d);
			}
		}
	}
	return pool;
}

function runRatchet({ root, baseArg }) {
	const errors = [];
	const warnings = [];
	const scanResults = scanRepository(root);

	const resolvedBase = resolveBaseRef(root, baseArg);
	let mergeBase;
	try {
		mergeBase = gitExec(root, ['merge-base', resolvedBase, 'HEAD']).trim();
	} catch {
		throw new Error(`cannot find merge-base between ${resolvedBase} and HEAD (the base commit must be fetched; a shallow checkout may lack it)`);
	}
	let baseCommit = mergeBase;
	let baseBaselineRaw = gitShowOptional(root, mergeBase, BASELINE_REL);
	if (baseBaselineRaw === undefined && mergeBase !== resolvedBase) {
		const tipRaw = gitShowOptional(root, resolvedBase, BASELINE_REL);
		if (tipRaw !== undefined) {
			baseCommit = resolvedBase;
			baseBaselineRaw = tipRaw;
		}
	}

	const isBootstrap = baseBaselineRaw === undefined;
	const changes = getChanges(root, mergeBase);

	const baselinePath = path.join(root, BASELINE_REL);
	const updateHint = path.resolve(root) === path.resolve(__dirname, '..')
		? 'npm run check:comments -- --update'
		: `node ${path.relative(root, __filename)} --root . --update`;

	if (!fs.existsSync(baselinePath)) {
		errors.push(isBootstrap
			? `${BASELINE_REL} is missing; run "${updateHint}" to generate it`
			: `${BASELINE_REL} is missing from this branch but exists on the base (${resolvedBase} @ ${baseCommit.slice(0, 10)}); rebase onto ${resolvedBase} instead of generating it`);
		return { ok: false, errors, warnings, isBootstrap };
	}

	const actualText = fs.readFileSync(baselinePath, 'utf8');
	const workParsed = parseBaselineFile(actualText, BASELINE_REL);
	if (!workParsed.okJson) {
		errors.push(...workParsed.errors);
		return { ok: false, errors, warnings, isBootstrap };
	}
	errors.push(...workParsed.errors);
	const workExempt = workParsed.exempt;
	const committedBaseline = workParsed.baseline;

	let baseBaseline = {};
	let baseExempt = {};
	if (!isBootstrap) {
		const baseParsed = parseBaselineFile(baseBaselineRaw, `base ${baseCommit}:${BASELINE_REL}`);
		if (!baseParsed.okJson) {
			errors.push(...baseParsed.errors);
			return { ok: false, errors, warnings, isBootstrap: false };
		}
		baseBaseline = baseParsed.baseline;
		baseExempt = baseParsed.exempt;
	}

	// An allowlist issue this change did not cause (a rule change on the base) only warns.
	const exemptChanged = !sameExempt(workExempt, baseExempt);
	for (const issue of validateExemptEntries(root, workExempt, scanResults, BASELINE_REL)) {
		const touched = exemptChanged || changes.changed.has(issue.file);
		(touched ? errors : warnings).push(issue.message);
	}

	if (!isBootstrap) {
		const pool = removedCommentLines(root, mergeBase, changes, scanResults, baseExempt);

		for (const [rel, scanned] of scanResults) {
			if (!changes.touched.has(rel)) continue;
			const oldPath = changes.renames.get(rel);
			const exemptInBase = hasOwn(baseExempt, oldPath || rel);
			const exemptInWork = hasOwn(workExempt, rel);
			const baseRel = oldPath || rel;
			const baseContent = gitShowOptional(root, mergeBase, baseRel);
			if (exemptInWork && (exemptInBase || baseContent === undefined)) continue;

			const baseRes = baseContent === undefined ? undefined : analyzeFile(baseRel, baseContent);
			if (baseRes && baseRes.thirdParty) continue;
			// Only the base can make a file third-party: a licence phrase added here does not exempt it.
			const res = scanned.thirdParty ? analyzeFile(rel, fs.readFileSync(path.join(root, rel), 'utf8'), true) : scanned;
			const renamedNote = oldPath ? ` (renamed from ${oldPath})` : '';
			for (const rule of RULE_ORDER) {
				const actual = res.counts[rule] || 0;
				const ceiling = baseRes ? baseRes.counts[rule] || 0 : 0;
				const baseHits = baseRes ? baseRes.violations.filter(v => v.rule === rule) : [];
				const unmatched = res.violations.filter(v => {
					if (v.rule !== rule) return false;
					const i = baseHits.findIndex(b => rule === 'R1' ? isSameRun(v, b) : b.key === v.key);
					if (i === -1) return true;
					baseHits.splice(i, 1);
					return false;
				});
				let added = unmatched;
				if (MOVABLE_RULES.includes(rule)) {
					const need = new Map();
					for (const [m, n] of res.lines[rule]) {
						const d = n - (baseRes ? baseRes.lines[rule].get(m) || 0 : 0);
						if (d > 0) need.set(m, d);
					}
					added = unmatched.filter(v => !coverLines(rule === 'R1' ? [...v.members] : [v.norm], need, pool[rule]));
				}
				if (added.length > 0) {
					const head = actual > ceiling ? `increased from ${ceiling} to ${actual}` : 'new violation not in the base';
					errors.push(`${rel}${renamedNote}: ${rule} (${RULE_LABELS[rule]}) ${head}`);
					for (const v of added) errors.push(`  ${rel}:${v.line}: [${rule}] ${v.text}`);
				}
			}
		}
	}

	const expectedCounts = buildCounts(scanResults, workExempt);
	const allFiles = Array.from(new Set([...Object.keys(committedBaseline), ...Object.keys(expectedCounts)])).sort();
	let mismatch = false;
	for (const file of allFiles) {
		const exp = (hasOwn(expectedCounts, file) && expectedCounts[file]) || {};
		const cur = (hasOwn(committedBaseline, file) && committedBaseline[file]) || {};
		if (sameEntry(cur, exp)) continue;
		// An untouched file whose exemption did not change may keep the base's entry: drift left on the base is not this change's.
		const mayKeepBase = !isBootstrap && !changes.changed.has(file)
			&& hasOwn(baseExempt, file) === hasOwn(workExempt, file);
		const base = (hasOwn(baseBaseline, file) && baseBaseline[file]) || {};
		if (mayKeepBase && sameEntry(cur, base)) continue;
		mismatch = true;
		const rules = Array.from(new Set([...Object.keys(exp), ...Object.keys(cur)])).sort();
		for (const r of rules) {
			const eVal = exp[r] || 0;
			const cVal = cur[r] || 0;
			if (eVal !== cVal) {
				const baseNote = mayKeepBase ? ` base=${base[r] || 0}` : '';
				errors.push(`${BASELINE_REL}: ${file} ${r} baseline=${cVal} actual=${eVal}${baseNote}`);
			}
		}
	}
	if (!mismatch && workParsed.errors.length === 0 && actualText.replace(/\r\n/g, '\n') !== formatBaseline(dropEmpty(committedBaseline), workExempt)) {
		mismatch = true;
		errors.push(`${BASELINE_REL} is not canonically formatted`);
	}
	if (mismatch) {
		errors.push(`Run "${updateHint}" to update ${BASELINE_REL} (only after fixing any increased violations above)`);
	}

	return {
		ok: errors.length === 0,
		errors,
		warnings,
		isBootstrap,
		filesScanned: scanResults.size,
		filesWithHits: Object.keys(expectedCounts).length,
	};
}

function parseCliArgs(argv) {
	const opts = {
		mode: 'ratchet',
		root: path.resolve(__dirname, '..'),
		base: undefined,
	};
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
		console.error(`check-comments: ${e.message}`);
		return 2;
	}

	if (opts.mode === 'update') {
		let res;
		try {
			res = runUpdate(opts.root);
		} catch (e) {
			console.error(`check-comments: ${e.message}`);
			return 2;
		}
		for (const w of res.warnings || []) console.warn(`check-comments warning: ${w}`);
		if (!res.ok) {
			console.error(`check-comments --update failed (${res.errors.length} issue(s)):`);
			for (const e of res.errors) console.error('  ' + e);
			return 1;
		}
		console.log(`Updated ${BASELINE_REL} (${res.filesWithHits} files with baseline counts)`);
		return 0;
	}

	let res;
	try {
		res = runRatchet({ root: opts.root, baseArg: opts.base });
	} catch (e) {
		console.error(`check-comments: ${e.message}`);
		return 2;
	}
	for (const w of res.warnings || []) console.warn(`check-comments warning: ${w}`);
	if (!res.ok) {
		console.error(`check-comments failed (${res.errors.length} issue(s)):`);
		for (const e of res.errors) console.error('  ' + e);
		return 1;
	}
	const bootNote = res.isBootstrap ? ' [bootstrap: no base baseline yet]' : '';
	console.log(`check-comments passed (${res.filesScanned} files scanned, ${res.filesWithHits} in baseline)${bootNote}`);
	return 0;
}

if (require.main === module) {
	process.exit(main(process.argv.slice(2)));
}

module.exports = {
	BASELINE_REL,
	isCommentedOutCode,
	extractComments,
	listCandidateFiles,
	gitExec,
	gitShowOptional,
	resolveBaseRef,
	getChanges,
	isPlainObject,
	analyzeFile,
	parseBaselineFile,
	formatBaseline,
	runUpdate,
	runRatchet,
	main,
};
