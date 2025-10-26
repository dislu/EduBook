import { createGlobalStyle } from 'styled-components';

const GlobalStyle = createGlobalStyle`
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }

  body {
    font-family: ${({ theme }) => theme.fonts.primary};
    line-height: 1.6;
    color: ${({ theme }) => theme.colors.text.primary};
    background-color: ${({ theme }) => theme.colors.background.primary};
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;
  }

  #root {
    min-height: 100vh;
  }

  .App {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
  }

  main {
    flex: 1;
  }

  a {
    text-decoration: none;
    color: inherit;
  }

  button {
    cursor: pointer;
    border: none;
    outline: none;
    font-family: inherit;
  }

  input, textarea, select {
    font-family: inherit;
    outline: none;
  }

  ul, ol {
    list-style: none;
  }

  img {
    max-width: 100%;
    height: auto;
  }

  .container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 ${({ theme }) => theme.spacing.md};
  }

  /* Utility Classes */
  .text-center {
    text-align: center;
  }

  .text-left {
    text-align: left;
  }

  .text-right {
    text-align: right;
  }

  .flex {
    display: flex;
  }

  .flex-col {
    flex-direction: column;
  }

  .items-center {
    align-items: center;
  }

  .justify-center {
    justify-content: center;
  }

  .justify-between {
    justify-content: space-between;
  }

  .gap-1 {
    gap: ${({ theme }) => theme.spacing.xs};
  }

  .gap-2 {
    gap: ${({ theme }) => theme.spacing.sm};
  }

  .gap-3 {
    gap: ${({ theme }) => theme.spacing.md};
  }

  .gap-4 {
    gap: ${({ theme }) => theme.spacing.lg};
  }

  .mb-1 {
    margin-bottom: ${({ theme }) => theme.spacing.xs};
  }

  .mb-2 {
    margin-bottom: ${({ theme }) => theme.spacing.sm};
  }

  .mb-3 {
    margin-bottom: ${({ theme }) => theme.spacing.md};
  }

  .mb-4 {
    margin-bottom: ${({ theme }) => theme.spacing.lg};
  }

  .mt-1 {
    margin-top: ${({ theme }) => theme.spacing.xs};
  }

  .mt-2 {
    margin-top: ${({ theme }) => theme.spacing.sm};
  }

  .mt-3 {
    margin-top: ${({ theme }) => theme.spacing.md};
  }

  .mt-4 {
    margin-top: ${({ theme }) => theme.spacing.lg};
  }

  .p-1 {
    padding: ${({ theme }) => theme.spacing.xs};
  }

  .p-2 {
    padding: ${({ theme }) => theme.spacing.sm};
  }

  .p-3 {
    padding: ${({ theme }) => theme.spacing.md};
  }

  .p-4 {
    padding: ${({ theme }) => theme.spacing.lg};
  }

  .w-full {
    width: 100%;
  }

  .h-full {
    height: 100%;
  }

  /* Responsive utilities */
  @media (max-width: ${({ theme }) => theme.breakpoints.md}) {
    .container {
      padding: 0 ${({ theme }) => theme.spacing.sm};
    }
  }
`;

export default GlobalStyle;