// CI lints without ../zkcml, so the EE types the CE sources reference resolve to error types: these four rules
// would flag every use of them, and their directives would look unused. The local gate and Jenkins keep both.
module.exports = [
	...require('./eslint.config.js'),
	{
		files: ['**/*.ts'],
		linterOptions: { reportUnusedDisableDirectives: 'off' },
		rules: {
			'@typescript-eslint/no-unsafe-member-access': 'off',
			'@typescript-eslint/no-unsafe-assignment': 'off',
			'@typescript-eslint/no-unsafe-argument': 'off',
			'@typescript-eslint/no-unsafe-return': 'off',
		}
	}
];
