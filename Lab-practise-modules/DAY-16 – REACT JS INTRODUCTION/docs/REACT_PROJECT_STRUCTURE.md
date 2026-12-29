# React Project Structure

```text
src/
  assets/       Images and static source assets
  components/   Reusable React components
  pages/        Page-level components
  styles/       Additional CSS files
  App.jsx       Application component composition
  App.css       Dashboard and component styles
  index.css     Global styles
  main.jsx      React DOM entry point
public/         Public static files
index.html      Browser HTML entry document
package.json    Dependencies and npm scripts
vite.config.js  Vite and React plugin configuration
```

`main.jsx` creates the React root and renders `App.jsx`. `App.jsx` composes `Header`, `Home`, and `Footer`. `Home.jsx` passes sample student objects to `StudentList`, which maps each object into a reusable `StudentCard`.
