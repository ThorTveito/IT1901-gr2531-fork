import { FlatCompat } from '@eslint/eslintrc';

const compat = new FlatCompat({
  baseDirectory: process.cwd(),
  recommended: true,
});

export default [
  ...compat.extends('react-app'),
  ...compat.extends('airbnb'),
  ...compat.extends('plugin:@typescript-eslint/recommended'),
  {
    rules: {
      "@typescript-eslint/no-unused-expressions": "off",
      "no-unused-expressions": "off",
      "react/jsx-filename-extension": [1, { extensions: [".tsx"] }],
      "import/extensions": "off",
      "import/no-unresolved": "off",
      "linebreak-style": "off",
      "react/react-in-jsx-scope": "off",
    },
  },
];
