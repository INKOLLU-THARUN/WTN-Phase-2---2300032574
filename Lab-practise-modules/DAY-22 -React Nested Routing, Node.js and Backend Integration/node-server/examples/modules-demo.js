const path = require('path');
const os = require('os');
const students = require('../data/students');

console.log('CommonJS custom module loaded:', students.length, 'students');
console.log('Built-in path module:', path.basename(__filename));
console.log('Built-in os module:', os.platform(), os.arch());
console.log('module.exports example:', typeof module.exports);
