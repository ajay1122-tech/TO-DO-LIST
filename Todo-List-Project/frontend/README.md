# Todo List — Frontend

A standalone vanilla HTML/CSS/JS frontend that communicates with the Spring Boot backend API.

## Files

| File         | Purpose                              |
|--------------|--------------------------------------|
| `index.html` | App structure (auth screen + todos)  |
| `style.css`  | Responsive premium design system     |
| `script.js`  | All logic — auth, API calls, render  |

## How to run

### Option 1: Open directly (simple)

Just double-click `index.html` to open it in your browser.

> **Note**: Browser CORS policies may block API requests when opening from `file://`.
> Use Option 2 for the best experience.

### Option 2: Serve with a local static server (recommended)

If you have Node.js installed:

```bash
npx serve .
```

Or with Python:

```bash
python -m http.server 5500
```

Then open **http://localhost:5500** in your browser.

## Backend connection

The `script.js` file has a line at the top:

```js
const API_BASE = 'http://localhost:8080';
```

Make sure the backend is running on port `8080` before using the frontend.
If your backend runs on a different port, update this line accordingly.

## Backend setup

See `../backend/README.md` for instructions on starting the backend.
