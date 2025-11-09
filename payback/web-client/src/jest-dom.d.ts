/// <reference types="@testing-library/jest-dom" />

declare namespace jest {
  interface Matchers<R> {
    toBeInTheDocument(): R;
    toHaveTextContent(text: string | RegExp): R;
    toHaveClass(className: string): R;
    toBeVisible(): R;
    toHaveFocus(): R;
    toBeDisabled(): R;
    toBeEnabled(): R;
    toBeChecked(): R;
    toHaveAttribute(attr: string, value?: string): R;
    toHaveValue(value: string | number): R;
    toHaveStyle(style: string | object): R;
    toHaveDisplayValue(value: string | RegExp | (string | RegExp)[]): R;
    toBeEmptyDOMElement(): R;
    toBeInvalid(): R;
    toBeValid(): R;
    toHaveAccessibleName(name?: string | RegExp): R;
    toHaveAccessibleDescription(description?: string | RegExp): R;
    toHaveErrorMessage(message?: string | RegExp): R;
  }
}
