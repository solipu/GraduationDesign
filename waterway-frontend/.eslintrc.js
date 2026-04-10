module.exports = {
  root: true,
  env: { node: true, browser: true, es6: true },
  extends: ['plugin:vue/essential', 'eslint:recommended'],
  parserOptions: { parser: 'babel-eslint', ecmaVersion: 2020 },
  rules: {
    'no-console': 'off',
    'no-debugger': 'off',
    'vue/multi-word-component-names': 'off',
    'vue/valid-v-bind-sync': 'off',
    'no-unused-vars': 'off'
  }
}
