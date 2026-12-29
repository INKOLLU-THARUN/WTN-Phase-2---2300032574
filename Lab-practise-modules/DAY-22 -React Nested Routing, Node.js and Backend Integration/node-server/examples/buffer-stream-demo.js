const fs = require('fs');
const path = require('path');
const sampleFile = path.join(__dirname, 'stream-sample.txt');

fs.writeFileSync(sampleFile, 'Node.js streams process data efficiently.');

const buffer = Buffer.from('Student Management', 'utf8');
console.log('Buffer:', buffer);
console.log('Buffer to string:', buffer.toString('utf8'));
console.log('First buffer byte:', buffer[0]);
buffer.fill('x', 0, 1);
console.log('Modified buffer:', buffer.toString('utf8'));

const reader = fs.createReadStream(sampleFile, { encoding: 'utf8' });
const writer = fs.createWriteStream(path.join(__dirname, 'stream-output.txt'));
reader.on('data', (chunk) => console.log('Readable stream chunk:', chunk));
reader.pipe(writer);
writer.on('finish', () => {
  console.log('Writable stream finished.');
  fs.unlinkSync(sampleFile);
});
