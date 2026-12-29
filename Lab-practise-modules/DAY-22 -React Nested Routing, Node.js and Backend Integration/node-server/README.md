# Node.js Student Server

The server uses only Node.js built-in modules for the core HTTP implementation. It does not use Express.

## Start

```bash
npm install
npm start
```

Set a custom port with `PORT=3001 npm start`. The default is `3001`.

## Endpoints

- `GET /api/students` - returns the student list.
- `GET /api/students/:id` - returns one student or `404`.
- Unknown routes return `404`.
- Unsupported methods return `405`.

## Demonstrations

Run from this directory:

```bash
npm run demo:modules
npm run demo:buffer-stream
npm run demo:file-system
```

- `examples/modules-demo.js` demonstrates CommonJS custom modules and built-in `path` and `os` modules.
- `examples/buffer-stream-demo.js` demonstrates Buffer and stream operations.
- `examples/file-system-demo.js` safely creates, updates, reads, and deletes its own demonstration file only.
