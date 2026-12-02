# Component Sandbox

This directory contains a development sandbox for testing and showcasing React components in isolation.

## Purpose

The sandbox allows you to:
- Test components visually without running the full application
- Develop and iterate on UI components quickly
- Showcase all available components and their variants
- Ensure components work correctly before they're used in generated code

## ⚠️ Important Notes

**This folder is EXCLUDED from code generation** - Files in this directory will not be copied when generating new applications.

---

## Usage

To start the component sandbox:

```bash
cd src/main/resources/codegen/skeleton/frontend
npm install
npx vite --config vite.config.dev.ts --mode development
```

This starts a development server on **port 5175** (not 5173 like the main app) that loads the ComponentTestPage for component testing.

Access at: http://localhost:5175

---

## How the Sandbox Works

### The Problem We're Solving

The skeleton frontend is a **template** used by origami-server to generate actual applications. It contains **placeholder values** (like `{{BACKEND_URL}}`) that get replaced during code generation.

**Problem:** We can't run the skeleton directly in development because:
- Configuration files have placeholders instead of real values
- Some files (like `config.ts`) don't exist yet - they're generated later
- We need to test components but don't want to affect the generation process

**Solution:** Use special `.dev` files that:
1. Have real values for development
2. Are excluded from code generation
3. Allow us to test components in isolation

### Architecture Overview

```
npx vite --config vite.config.dev.ts --mode development
    ↓
Uses: vite.config.dev.ts (special dev configuration)
    ↓
Loads: index.dev.html (instead of index.html)
    ↓
Runs: main.dev.tsx → App.dev.tsx → ComponentTestPage
    ↓
Uses: config.dev.ts (real values, not placeholders)
```

---

## Key Files Explained

### 1. `vite.config.dev.ts` - Development Build Configuration

This is the **Vite configuration** used only for the sandbox. It does two important things:

#### A) Serves index.dev.html Instead of index.html
```typescript
// Custom plugin that intercepts requests to "/" and serves index.dev.html
function devHtmlPlugin(): Plugin {
  return {
    name: 'dev-html-plugin',
    configureServer(server) {
      // When you visit http://localhost:5175/
      // It serves index.dev.html instead of index.html
    },
  };
}
```

**Why?** Because `index.html` might have placeholders that would break in dev mode.

#### B) Redirects Import Paths Using Aliases
```typescript
alias: [
  // When code tries to import '../constants/config'
  // Vite redirects it to '../constants/config.dev.ts' instead
  { find: /^\.\.\/constants\/config$/, replacement: resolve(__dirname, 'src/constants/config.dev.ts') },
]
```

**Why?** Some files import `config.ts` which doesn't exist in the skeleton (it's generated later). The alias automatically redirects these imports to `config.dev.ts` which has real values for development.

### 2. `index.dev.html` - Development Entry Point

This is the HTML file that loads when you run the sandbox. It's identical to `index.html` but serves as the development entry point and loads `main.dev.tsx`.

### 3. `main.dev.tsx` - Development Bootstrap

The entry point that initializes React and loads `App.dev.tsx`. Think of it as the "start" button for the sandbox.

```typescript
import App from './App.dev.tsx';  // Loads the dev version of the app
createRoot(document.getElementById('root')!).render(<App />);
```

### 4. `App.dev.tsx` - Simplified Application Shell

A minimal app that only loads the ComponentTestPage for testing. It includes `AuthProvider` so components that use authentication (like Layout) can work.

```typescript
// Wraps everything in AuthProvider so useAuth() works
<AuthProvider>
  <Router>
    <ComponentTestPage />
  </Router>
</AuthProvider>
```

**Note:** In production, the real `App.tsx` has more providers and routes. This dev version is simplified.

### 5. `config.dev.ts` - Real Configuration Values

Contains **actual values** for development (not placeholders):

```typescript
export const config = {
  BACKEND_API_PATH: 'api',
  BACKEND_URL: 'http://localhost:8080',  // Real value!
  APP_NAME: 'Component Sandbox - Dev',
  FRONTEND_PORT: '5173',
};
```

In production, `config.ts` is generated with real values for each application. In the sandbox, we use `config.dev.ts` instead (redirected via Vite aliases).

### 6. `Layout.dev.tsx` - Simplified Layout (Optional)

An alternative to `Layout.tsx` that doesn't require authentication. Shows "Development Mode" instead of user info.

**When to use:**
- When you want to test components without authentication
- When you want a simpler layout for testing

**Currently:** The sandbox uses the regular `Layout.tsx` with `AuthProvider`, but you can switch to `Layout.dev.tsx` if needed.

---

## What Gets Loaded vs Generated

### Loaded in Sandbox (`.dev` files)
These files are **only used during development** and are **excluded from code generation**:

```
✓ vite.config.dev.ts     → Dev build config with aliases
✓ index.dev.html         → Dev HTML entry point  
✓ main.dev.tsx           → Dev bootstrap script
✓ App.dev.tsx            → Simplified app for testing
✓ config.dev.ts          → Real config values
✓ Layout.dev.tsx         → Optional simplified layout
✓ useAuth.dev.ts         → Optional mock auth hook
✓ sandbox/               → All sandbox test files
```

### Generated in Production
These files are **copied during code generation** with placeholders replaced:

```
✓ index.html             → Main HTML (with real values)
✓ main.tsx              → Production bootstrap
✓ App.tsx               → Full app with all routes
✓ config.ts             → Generated with real config
✓ Layout.tsx            → Full layout with auth
✓ All components/       → All UI components
```

---

## Component Testing

The `ComponentTestPage.tsx` showcases all available common components with various configurations:

### Available Components
- **LoadingSpinner** - Animated loading spinners with sizes, colors, and overlay mode
- **Icon** - Icon system with sizes and colors
- **Button** - All variants (full, outlined, text) and actions
- **TextInput** - Text inputs with labels, icons, validation
- **DateInput** - Date picker with custom formats
- **ToggleSwitch** - Toggle/switch control with labels and sizes
- **Form** - Dynamic forms with sections and validation
- **DataGrid** - Data tables with actions
- **DataPagination** - Pagination controls
- **FilterControls** - Filter panels
- **GlobalActionsToolbar** - Action button toolbars
- **MenuEntry** - Navigation menu items
- **Dialogs** - Confirmation and error dialogs

Each component section can be expanded/collapsed by clicking on it.

---

## Making Changes

### To Update a Component

1. Edit the component in `src/components/common/[ComponentName]/`
2. The change is reflected **immediately** in the sandbox (hot reload)
3. The change is also included in **code generation** automatically

### To Add New Components to Test

1. Import the component in `ComponentTestPage.tsx`
2. Add a new section to showcase it
3. Test all variants and states

### To Change Sandbox Behavior

1. Edit `App.dev.tsx` to change providers or routing
2. Edit `vite.config.dev.ts` to add new aliases or change config
3. Edit `config.dev.ts` to change development values

---

## Troubleshooting

### Port Already in Use
The sandbox runs on port **5175**. If it's in use:
```bash
# Find and kill the process using port 5175
lsof -ti:5175 | xargs kill -9
```

### Import Errors for config or useAuth
If you see errors about missing `config.ts` or `useAuth.ts`:
1. Make sure the server is running with `vite.config.dev.ts` (via `npx vite --config vite.config.dev.ts --mode development`)
2. Restart the dev server completely - aliases are only loaded at startup
3. Check that the aliases in `vite.config.dev.ts` are correct

### Components Not Updating
If changes don't appear:
1. Check the browser console for errors
2. Try a hard refresh (Cmd+Shift+R or Ctrl+Shift+R)
3. Restart the dev server

---

## For Non-Frontend Developers

### What is Vite?
Vite is a build tool that:
- Runs a development server with hot reload (changes appear instantly)
- Bundles your code for production
- Handles TypeScript, React, CSS, etc.

### What are Aliases?
Aliases let you redirect imports:
```typescript
// Code says: import { config } from '../constants/config'
// Alias redirects to: import { config } from '../constants/config.dev.ts'
```

Think of it like a forwarding address - code asks for one file, but Vite gives it another.

### What is AuthProvider?
React uses "Context" to share data across components. `AuthProvider` provides authentication data (like username, login status) to all child components. Components use `useAuth()` to access this data.

In the sandbox, `AuthProvider` gives fake data so components can be tested without a real backend.

---

## Summary

The sandbox is a **parallel development environment** that:
- Uses `.dev` files with real values (not placeholders)
- Redirects imports to dev files using Vite aliases  
- Runs independently from production code
- Allows safe component testing without affecting generation

**Remember:** Files with `.dev` in the name are **never copied during code generation** - they exist only for development.
