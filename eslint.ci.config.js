// CI lints without ../zkcml, so the EE types the CE sources reference resolve to error types;
// these four rules would then flag every use of them. The local gate and Jenkins keep them.
module.exports = [
	...require('./eslint.config.js'),
	{
		files: ['**/*.ts'],
		rules: {
			'@typescript-eslint/no-unsafe-member-access': 'off',
			'@typescript-eslint/no-unsafe-assignment': 'off',
			'@typescript-eslint/no-unsafe-argument': 'off',
			'@typescript-eslint/no-unsafe-return': 'off',
		}
	}
];
