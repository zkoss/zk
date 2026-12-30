/* pkg.ts

Purpose:
	The package utilities (part of zk)
Description:

History:
	Tue Oct  7 16:32:04     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
var _loaded = {'zk': true},
	_xloadings: string[] = [], //loading (exclude loaded)
	_loadedsemis: string[] = [], //loaded but not inited
	_afterLoadFronts: CallableFunction[] = [],
	_afterLoads: CallableFunction[] = [],
	_afterPkgLoad: Record<string, CallableFunction[]> = {},
	_pkgdepend: Record<string, string[]> = {},
	_pkgver: Record<string, string> = {},
	_pkghosts: Record<string, string[]> = {}/*package host*/,
	_defhost: string[] = []/*default host*/,
	_loadFailed = false, //a package or a named script failed since the last time everything was loaded
	_loading = Object.assign({'zul.lang': true}, _loaded); //loading (include loaded)

//We don't use e.onload since Safari doesn't support t
//See also Bug 1815074
function markLoading(nm: string): void {
	_loading[nm] = true;

	_xloadings.push(nm);
	if (updCnt() == 1) {
		zk.disableESC();
	}
}
function doEnd(afs: CallableFunction[], wait?): void {
	for (var fn: undefined | CallableFunction; fn = afs.shift();) {
		if (updCnt() || (wait && _loadedsemis.length)) {
			afs.unshift(fn);
			return;
		}
		try {
			fn();
		} catch (e) { // the others, such as a waiting mount, still have to run
			setTimeout(function () {
				throw e;
			}, 0);
		}
	}
}
function updCnt(): number {
	return (zk.loading = _xloadings.length);
}
function unmarkLoading(nm: string): void {
	(_loading as Record<string, boolean>)[nm] = false;
}
// A script that fails to load never reports itself as loaded: tell the user and stop waiting for it.
function loadFailed(nm: string, uri: string): void {
	if (!_xloadings.$remove(nm)) return; // it did report itself
	unmarkLoading(nm);
	_loadFailed = true;
	const done = !updCnt();
	zk.error(window.msgzk ? msgzk.FAILED_TO_LOAD + uri + '\n' + msgzk.FAILED_TO_LOAD_DETAIL : 'Failed to load ' + uri);
	if (done) {
		zk.enableESC();
		doAllEnd();
	}
}
// Runs what waits for all packages.
function doAllEnd(): void {
	doEnd(_afterLoadFronts);
	if (_loadFailed && !updCnt()) {
		_loadFailed = false;
		// What is not initialized yet waits for the one that failed: a later load has to try both again.
		_loadedsemis.splice(0).forEach(unmarkLoading);
	}
	doEnd(_afterLoads, 1);
}

/**
 * Marks a package as loaded (or as loading, if it is waiting for its initialization),
 * and, once nothing is loading any more, runs the functions registered
 * with {@link afterLoad}.
 * It is called by the generated package descriptors (`.wpd`) and {@link zk.$package};
 * you rarely need to call it directly.
 * @param pkg - the package name
 * @param wait - whether the package is loaded but not initialized yet. If true,
 * the package is not regarded as loaded, and the functions registered with
 * {@link afterLoad} for this package, or without a package, are not run until it is
 * marked again without `wait`. Those for packages already loaded may still run.
 */
export function setLoaded(pkg: string, wait?: boolean): void {
	_xloadings.$remove(pkg);
	_loading[pkg] = true;

	if (wait) {
		if (!_loaded[pkg]) _loadedsemis.push(pkg);
	} else {
		_loadedsemis.$remove(pkg);
		_loaded[pkg] = true;

		var afpk = _afterPkgLoad[pkg];
		if (afpk) {
			delete _afterPkgLoad[pkg];
			_afterLoadFronts.$addAll(afpk);
		}

		var deps = _pkgdepend[pkg];
		if (deps) {
			delete _pkgdepend[pkg];
			for (var pn: string | undefined; pn = deps.shift();)
				zk.load(pn);
		}
	}

	if (!updCnt()) {
		try {
			zk.enableESC();
		} catch (ex) {
			zk.debugLog((ex as Error).message ?? ex);
		}
		doAllEnd();
	}
}
/**
 * Notifies ZK that the name of the JavaScript file is loaded.
 * This method is designed to be used with {@link loadScript}, such
 * that ZK Client knows if a JavaScript file is loaded.
 * @param name - the name of the JavaScript file.
 * It must be the same as the one passed to {@link loadScript}.
 */
export function setScriptLoaded(name: string): void {//_zkf,
	zk.setLoaded(name);
}

/**
 * Tests if a package is loaded (or being loaded).
 * @param pkg - the package name
 * @param loading - whether to regard a package that is being loaded as loaded.
 * If true is specified, this method returns true if the package is loaded or being loaded. If false or omitted, it returns true only if the package is loaded.
 * @returns true if loaded
 * @see {@link load}
 */
export function isLoaded(pkg: string, loading?: boolean): boolean {
	return !!((loading && _loading[pkg]) || _loaded[pkg]);
}
/**
 * Loads the specified package(s). This method is called automatically when mounting the peer widgets. However, if an application developer wants to access JavaScript packages that are not loaded, he has to invoke this method.
 *
 * The loading of a package is asynchronous, so you cannot create the widget immediately.
 * Rather, use the `func` argument, or use {@link afterLoad} to execute.
 * ```ts
 * zk.load('zul.utl', function () {
 *   new zul.utl.Timer();
 * });
 * ```
 * @param pkg - the package name. To load several packages, separate them with a comma.
 * @param func - the function to execute after all packages are loaded. Ignored if omitted. Notice that func won't be executed until all requested packages are loaded; not just what are specified here.
 * @returns true if nothing needs to be loaded, i.e., the packages are loaded and no other
 * package is being loaded
 */
export function load(pkg: string, func?: CallableFunction): boolean
/**
 * Loads the specified package(s) from the URI of the given desktop. This method is called
 * automatically when mounting the peer widgets. However, if an application developer
 * wants to access JavaScript packages that are not loaded, he has to invoke this method.
 *
 * The loading of a package is asynchronous, so you cannot create the widget immediately.
 * Rather, use the `func` argument, or use {@link afterLoad} to execute.
 * @param pkg - the package name. To load several packages, separate them with a comma.
 * @param dt - the desktop used to get URI of the JavaScript file ({@link ajaxURI}). If
 * omitted, the default desktop (normally the last one created) is used.
 * @param func - the function to execute after all packages are loaded. Ignored if omitted. Notice that func won't be executed until all requested packages are loaded; not just what are specified here.
 * @returns true if nothing needs to be loaded, i.e., the packages are loaded and no other
 * package is being loaded
 * @see {@link load}
 */
export function load(pkg: string, dt?: zk.Desktop, func?: CallableFunction): boolean
export function load(pkg: string, dt?: zk.Desktop | CallableFunction, func?: CallableFunction): boolean {
	if (typeof dt == 'function') {
		if (func)
			throw 'At most one function allowed';
		else {
			func = dt as () => void;
			dt = undefined;
		}
	}

	if (func) zk.afterLoad(pkg, func, true);

	var loading;
	for (var pkgs = pkg.split(','), j = pkgs.length; j--;) {
		pkg = pkgs[j].trim();
		if (!zk._load(pkg, dt))
			loading = true;
	}
	return !loading;
}
/** @internal */
export function _load(pkg: string, dt?: zk.Desktop): boolean { //called by mount.js (better performance)
	if (!pkg || _loading[pkg])
		return !zk.loading && !_loadedsemis.length;
		//since pkg might be loading (-> return false)

	markLoading(pkg);

	var e = document.createElement('script'),
		uri = pkg + '.wpd',
		host = zk.getHost(pkg, true);
	e.type = 'text/javascript';
	e.charset = 'UTF-8';

	if (!uri.startsWith('/')) uri = '/' + uri;

	if (host) uri = host + '/web/js' + uri;
	else
		uri = zk.ajaxResourceURI('/js' + uri, zk.getVersion(pkg), {desktop: dt});
	e.src = uri;
	// a script that cannot be parsed, or an HTML page sent in its place, fires load, not error
	e.onload = e.onerror = function () {
		loadFailed(pkg, uri);
	};
	jq.head()?.appendChild(e);
	return false;
}

/**
 * Loads a JavaScript file.
 * @param src - the URL of the JavaScript file.
 * @param name - the name that identifies the file while it is loading.
 * Specify a non-empty string if you want ZK not to create widgets until
 * this file is loaded. Ignored if not specified.
 * If you specify a name here, you have to call {@link setScriptLoaded}
 * when the script is loaded. Otherwise, {@link zk.loading} won't be zero
 * and ZK Client Engine is halted.
 * @param charset - the charset. UTF-8 is assumed if omitted.
 * @param force - whether to load the script even if the name is loaded or being loaded
 * (it is skipped if `name` is specified and the name is already loaded or loading).
 * @param callback - the function to execute after the JavaScript file loaded. (since 9.6.3)
 */
export function loadScript(src: string, name?: string, charset?: string, force?: boolean, callback?: CallableFunction): void { // FIXME: return ZKCoreUtilityStatic;
	if (name) {
		if (!force && zk.isLoaded(name, true))
			return;
		markLoading(name);
	}

	var e = document.createElement('script');
	e.type = 'text/javascript';
	e.charset = charset || 'UTF-8';
	e.src = src;
	if (callback) {
		e.onload = function () {
			callback();
		};
	}
	if (name) {
		e.onerror = function () {
			loadFailed(name, src);
		};
	}
	jq.head()?.appendChild(e);
}
/**
 * Loads a CSS file by appending a `link` element to the document head.
 * @param href - the URL of the CSS file.
 * @param id - the identifier. Ignored if not specified.
 * @param media - the media attribute. Ignored if not specified.
 * @param callback - function to execute after the CSS file loaded. (since 9.6.3)
 * @since 5.0.4
 */
export function loadCSS(href: string, id?: string, media?: string, callback?: CallableFunction): void {
	var ln = document.createElement('link');
	if (id) ln.id = id;
	ln.rel = 'stylesheet';
	ln.type = 'text/css';
	ln.href = href;

	if (callback) {
		ln.onload = function () {
			callback();
		};
	}
	if (media) ln.media = media;
	jq.head()?.appendChild(ln);
}

/**
 * Returns the version of the specified package.
 * If the package has no version of its own, the version of its closest
 * parent package (e.g., `zul` for `zul.wgt`) is returned.
 * @param pkg - the package name
 * @returns the version, or `undefined` if not available
 */
export function getVersion(pkg: string): string | undefined {
	for (var ver: string | undefined; pkg; pkg = pkg.substring(0, pkg.lastIndexOf('.')))
		if (ver = _pkgver[pkg])
			return ver;
	return undefined;
}
/**
 * Sets the version of the specified package.
 * @param pkg - the package name
 * @param ver - the version
 */
export function setVersion(pkg: string, ver: string): void {
	_pkgver[pkg] = ver;
}
/**
 * Declares a package that must be loaded when loading another package.
 *
 * Notice that it doesn't guarantee the loading order of the two packages. Thus, it is
 * better to do in {@link afterLoad} if a code snippet depends on both packages.
 * @param a - the name of the package that depends on another package. In other words,
 * once this package is loaded (immediately, if it already is), the package `b` is
 * loaded too.
 * @param b - the name of the package that shall be loaded when `a` is loaded.
 * In other words, it reads "a depends on b".
 * @see {@link afterLoad}
 */
export function depends(a: string, b: string): void {
	if (a && b) {
		if (_loaded[a])
			zk.load(b);
		else {
			if (_pkgdepend[a]) _pkgdepend[a].push(b);
			else _pkgdepend[a] = [b];
		}
	}
}

/**
 * Declares a function that shall be executed after all requested packages are loaded
 * (i.e., {@link zk.loading} is 0).
 * If all packages have been loaded, the function is executed immediately
 * and this method returns true.
 * @param func - the function to execute
 * @returns whether func has been executed
 * @see {@link afterLoad}
 * @see {@link depends}
 * @see {@link load}
 */
export function afterLoad(func: CallableFunction): boolean
/**
 * Declares a function that shall be executed only if the specified
 * package(s) are loaded (and {@link zk.loading} is 0). Notice that it won't cause the
 * package(s) to execute. Rather, it defers the execution of the specified function until
 * someone else loads the package (by use of {@link load}).
 *
 * To know whether all requested packages are loaded (i.e., ZK is not loading any
 * package), you can check {@link zk.loading} if it is 0.
 *
 * Notice that, once the packages are loaded, the functions specified in the second
 * format are queued ahead of those specified in the first format.
 * @example
 * Declaring the functions in the different formats.
 * ```ts
 * zk.afterLoad('foo', function() {new foo.Foo();});
 * zk.afterLoad('foo1,foo2', function() {new foo1.Foo(foo2.Foo);});
 * zk.afterLoad(function() {});
 * ```
 * @param pkgs - the package(s) that the specified function depends on. In other words, the function is evaluated only if the package(s) are loaded. If you want to specify multiple packages, separate them with comma.
 * @param func - the function to execute
 * @param front - whether to queue the function ahead of those registered without
 * `front` if the packages are already loaded but something else is still loading.
 * It is for ZK's internal use ({@link load} registers its callback in this way).
 * @see {@link afterLoad}
 * @see {@link depends}
 * @see {@link load}
 */
export function afterLoad(pkgs: string, func: CallableFunction, front?: boolean): void
// eslint-disable-next-line @typescript-eslint/no-invalid-void-type
export function afterLoad(a: string | CallableFunction, b?: CallableFunction, front?: boolean): boolean | void {
	if (typeof a == 'string') {
		if (!b) return true;

		for (var pkgs = a.split(','), j = pkgs.length; j--;) {
			var p = pkgs[j].trim();
			if (p && !_loaded[p]) {
				while (j--) {
					var p2 = pkgs[j].trim();
					if (p2 && !_loaded[p2]) {
						var a1 = a, b1 = b;
						b = function () {
							zk.afterLoad(a1, b1, front);
						};
						break;
					}
				}

				if (_afterPkgLoad[p]) _afterPkgLoad[p].push(b);
				else _afterPkgLoad[p] = [b];
				return false;
			}
		}

		a = b;
	}

	if (a) {
		if (zk.loading || _loadedsemis.length) {
			(front ? _afterLoadFronts : _afterLoads).push(a);
			return false;
		}
		a(); //note: we cannot use jq(a); otherwise, user cannot use it embedded script (test: zk light's helloword.html)
		return true;
	}
}
/**
 * Returns the URI of the server (so called host) for the specified package.
 *
 * ZK Client Engine loads the packages from the same server that returns the HTML page.
 * If a package might be loaded from a different server, you can invoke {@link setHost} to
 * specify it and then {@link getHost} will return the correct URL for the
 * specified package.
 * @param pkg - the package name
 * @param js - whether the returned URL is used to load the JavaScript file.
 * {@link load} will pass true to this argument to indicate the URI is used to load the
 * JavaScript file. However, if you just want the URL to send the request back (such as
 * json-p with jQuery's json), pass false to this argument.
 * @returns the host (or, if `js` is true, the host followed by the resource URI), or
 * `undefined` if the package is loaded from the same server
 * @see {@link setHost}
 */
export function getHost(pkg: string, js: boolean): string {
	for (var p in _pkghosts)
		if (pkg.startsWith(p))
			return _pkghosts[p][js ? 1 : 0];
	return _defhost[js ? 1 : 0];
}
/**
 * Defines the URL of the host for serving the specified packages.
 * @param host - the host, such as `https://www.zkoss.org`.
 * @param resURI - the resource URI, such as `/zkdemo/zkau`,
 * that is used to load the JavaScript files
 * @param pkgs - an array of package names (String)
 * @see {@link getHost}
 */
export function setHost(host: string, resURI: string, pkgs: string[]): void {
	var hostRes = host + resURI;
	if (!_defhost.length)
		for (var scs = document.getElementsByTagName('script'), j = 0, len = scs.length;
		j < len; ++j) {
			var src = scs[j].src;
			if (src)
				if (src.startsWith(host)) {
					_defhost = [host, hostRes];
					break;
				} else if (src.includes('/zk.wpd'))
					break;
		}
	for (var j = 0; j < pkgs.length; ++j)
		_pkghosts[pkgs[j]] = [host, hostRes];
}

zk.copy(zk, {
	setLoaded,
	setScriptLoaded,
	isLoaded,
	load,
	_load,
	loadScript,
	loadCSS,
	getVersion,
	setVersion,
	depends,
	afterLoad,
	getHost,
	setHost,
});