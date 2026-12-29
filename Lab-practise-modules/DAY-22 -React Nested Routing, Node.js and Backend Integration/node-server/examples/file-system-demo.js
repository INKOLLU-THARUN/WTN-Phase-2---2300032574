const fs = require('fs');
const path = require('path');
const demoFile = path.join(__dirname, 'safe-demo-file.txt');

fs.writeFileSync(demoFile, 'Day-22 file system demonstration');
console.log('Created:', fs.readFileSync(demoFile, 'utf8'));
fs.appendFileSync(demoFile, '\nUpdated safely.');
console.log('Updated:', fs.readFileSync(demoFile, 'utf8'));
fs.unlinkSync(demoFile);
console.log('Deleted demonstration file:', !fs.existsSync(demoFile));
