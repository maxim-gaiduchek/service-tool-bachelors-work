import { configs, plugins } from 'eslint-config-airbnb-extended';
import prettierConfig from 'eslint-config-prettier/flat';
import simpleImportSort from 'eslint-plugin-simple-import-sort';
import globals from 'globals';

export default [
    { ignores: ['dist/', 'node_modules/'] },
    plugins.stylistic,
    plugins.importX,
    plugins.react,
    plugins.reactA11y,
    plugins.reactHooks,
    plugins.typescriptEslint,
    ...configs.base.recommended,
    ...configs.react.recommended,
    ...configs.base.typescript,
    ...configs.react.typescript,
    {
        name: 'service-tool/rules',
        languageOptions: {
            globals: globals.browser,
        },
        plugins: {
            'simple-import-sort': simpleImportSort,
        },
        rules: {
            'no-use-before-define': 'off',
            '@typescript-eslint/no-use-before-define': 'off',
            '@typescript-eslint/no-empty-object-type': 'off',
            'react/react-in-jsx-scope': 'off',
            'react/jsx-uses-react': 'off',
            'react/jsx-filename-extension': ['warn', { extensions: ['.tsx'] }],
            'react/jsx-props-no-spreading': 'off',
            'react/prop-types': 'off',
            'react/require-default-props': [
                'warn',
                { ignoreFunctionalComponents: true },
            ],
            'react-hooks/rules-of-hooks': 'error',
            'react-hooks/exhaustive-deps': 'warn',
            'react/function-component-definition': [
                'error',
                {
                    namedComponents: ['function-declaration', 'arrow-function'],
                    unnamedComponents: [
                        'function-expression',
                        'arrow-function',
                    ],
                },
            ],
            'import-x/extensions': [
                'error',
                'ignorePackages',
                { ts: 'never', tsx: 'never' },
            ],
            'import-x/prefer-default-export': 'off',
            'import-x/no-cycle': 'off',
            'import-x/no-unresolved': 'error',
            'no-restricted-imports': [
                'error',
                {
                    patterns: [
                        {
                            group: ['../**'],
                            message:
                                'Use absolute imports instead of relative paths',
                        },
                    ],
                },
            ],
            'simple-import-sort/imports': [
                'error',
                {
                    groups: [
                        ['^react$', '^react-dom$'],
                        ['^@?\\w'],
                        [
                            '^(auth|api|components|layouts|pages|routes|errors|utils|hooks)(/.*|$)',
                        ],
                        ['^components(/.*|$)'],
                        ['^features/(?!domain(?:/|$))'],
                        ['^features/domain(/.*|$)'],
                        ['^pages(/.*|$)'],
                        ['^hooks(/.*|$)'],
                        ['^styles(/.*|$)'],
                        ['^utils(/.*|$)'],
                        ['^\\.\\.(?!/?$)', '^\\.\\./?$'],
                        ['^\\./(?=.*/)(?!/?$)', '^\\.(?!/?$)', '^\\./?$'],
                        ['^.+\\.(css|scss)$'],
                    ],
                },
            ],
            'import-x/no-extraneous-dependencies': [
                'error',
                {
                    devDependencies: [
                        '**/vite.config.{js,ts}',
                        '**/*.config.{js,ts}',
                    ],
                },
            ],
        },
    },
    prettierConfig,
];
