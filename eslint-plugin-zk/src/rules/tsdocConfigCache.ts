/*
Adapted from https://github.com/microsoft/tsdoc/blob/main/eslint-plugin/src/ConfigCache.ts

Copyright (c) Microsoft Corporation. All rights reserved.

MIT License

Permission is hereby granted, free of charge, to any person obtaining
a copy of this software and associated documentation files (the
"Software"), to deal in the Software without restriction, including
without limitation the rights to use, copy, modify, merge, publish,
distribute, sublicense, and/or sell copies of the Software, and to
permit persons to whom the Software is furnished to do so, subject to
the following conditions:

The above copyright notice and this permission notice shall be
included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
*/
// Adapted from tsdoc/eslint-plugin/src/ConfigCache.ts
import { TSDocConfigFile } from '@microsoft/tsdoc-config';
import * as path from 'path';

interface ICachedConfig {
	loadTimeMs: number;
	lastCheckTimeMs: number;
	configFile: TSDocConfigFile;
}

// How often to check for modified input files. Evict the cache entry when a file's modification timestamp has changed.
const CACHE_CHECK_INTERVAL_MS = 3_000;
// Evict old entries from the cache after this much time, regardless of whether the file was detected as being modified or not.
const CACHE_EXPIRE_MS = 20_000;
// If this many objects accumulate in the cache, then it is cleared to avoid a memory leak.
const CACHE_MAX_SIZE = 100;
// configFilePath -> config
const cachedConfigs = new Map<string, ICachedConfig>();

/**
 * Node.js equivalent of performance.now().
 */
function getTimeInMs(): number {
	const [seconds, nanoseconds] = process.hrtime();
	return seconds * 1_000 + nanoseconds / 1_000_000;
}

export function getForSourceFile(sourceFilePath: string): TSDocConfigFile {
	const sourceFileFolder = path.dirname(path.resolve(sourceFilePath));
	// First, determine the file to be loaded. If not found, the configFilePath will be an empty string.
	const configFilePath = TSDocConfigFile.findConfigPathForFolder(sourceFileFolder);
	// If configFilePath is an empty string, then we'll use the folder of sourceFilePath as our cache key.
	const cacheKey = configFilePath || sourceFileFolder + '/';
	const nowMs = getTimeInMs();

	let cachedConfig = cachedConfigs.get(cacheKey);
	if (cachedConfig) {
		const loadAgeMs = nowMs - cachedConfig.loadTimeMs;
		const lastCheckAgeMs = nowMs - cachedConfig.lastCheckTimeMs;

		// Is the cached object still valid?
		if (loadAgeMs < 0 || CACHE_EXPIRE_MS < loadAgeMs) {
			cachedConfig = undefined;
			cachedConfigs.delete(cacheKey);
		} else if (lastCheckAgeMs < 0 || CACHE_CHECK_INTERVAL_MS < lastCheckAgeMs) {
			cachedConfig.lastCheckTimeMs = nowMs;
			if (cachedConfig.configFile.checkForModifiedFiles()) {
				// Invalidate the cache because it failed to load completely
				cachedConfig = undefined;
				cachedConfigs.delete(cacheKey);
			}
		}
	}

	// Load the object
	if (!cachedConfig) {
		if (cachedConfigs.size > CACHE_MAX_SIZE) {
			cachedConfigs.clear(); // avoid a memory leak
		}
		cachedConfig = {
			configFile: TSDocConfigFile.loadFile(configFilePath),
			lastCheckTimeMs: nowMs,
			loadTimeMs: nowMs
		};
		cachedConfigs.set(cacheKey, cachedConfig);
	}

	return cachedConfig.configFile;
}
