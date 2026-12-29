const http = require('http');
const students = require('../data/students');

const PORT = Number(process.env.PORT) || 3001;

function sendJson(response, statusCode, payload) {
  response.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Content-Type',
    'Access-Control-Allow-Methods': 'GET, OPTIONS'
  });
  response.end(JSON.stringify(payload));
}

const server = http.createServer((request, response) => {
  try {
    if (request.method === 'OPTIONS') {
      sendJson(response, 204, {});
      return;
    }

    if (request.method !== 'GET') {
      sendJson(response, 405, { error: 'Method not allowed' });
      return;
    }

    const parsedUrl = new URL(request.url, 'http://127.0.0.1');

    if (parsedUrl.pathname === '/api/students') {
      sendJson(response, 200, { students });
      return;
    }

    const match = parsedUrl.pathname.match(/^\/api\/students\/([^/]+)$/);
    if (match) {
      const student = students.find((item) => String(item.id) === decodeURIComponent(match[1]));
      if (!student) {
        sendJson(response, 404, { error: 'Student not found' });
        return;
      }
      sendJson(response, 200, { student });
      return;
    }

    if (parsedUrl.pathname === '/') {
      sendJson(response, 200, {
        name: 'Day-22 Student Management Node.js API',
        endpoints: ['/api/students', '/api/students/:id']
      });
      return;
    }

    sendJson(response, 404, { error: 'Invalid route' });
  } catch (error) {
    console.error('Unexpected server error:', error);
    sendJson(response, 500, { error: 'Unexpected server error' });
  }
});

server.listen(PORT, '127.0.0.1', () => {
  console.log(`Student API running at http://127.0.0.1:${PORT}`);
});

module.exports = server;
