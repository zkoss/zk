/* util.ts

		Purpose:
				
		Description:
				
		History:
				Wed Jul 20 16:53:42 CST 2022, Created by learningstud

Copyright (C) 2022 Potix Corporation. All Rights Reserved.
*/
import { ESLintUtils } from '@typescript-eslint/utils';
import { homepage } from '../package.json';

interface ZkPluginDocs {
	recommended: string;
}

const rulesURL = new URL('/rules', homepage).href;
export const createRule = ESLintUtils.RuleCreator<ZkPluginDocs>(name => `${rulesURL}/${name}`);
export import getParserServices = ESLintUtils.getParserServices;