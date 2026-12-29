# Render Props

A render prop is a function passed through props that tells a component what UI to render. `MouseTracker` owns mouse position state and provides `{ x, y }` to render functions.

This pattern shares behavior while allowing different visual output. Compared with HOCs, render props make the data passed to reused logic explicit.
