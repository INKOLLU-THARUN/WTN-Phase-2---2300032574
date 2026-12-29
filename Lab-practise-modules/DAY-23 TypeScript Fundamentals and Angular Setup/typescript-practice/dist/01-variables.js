"use strict";
// let is block scoped and can be reassigned.
let currentSemester = 3;
currentSemester = 4;
// const is block scoped and cannot be reassigned.
const universityName = "KL University";
// var is function scoped and has a shared legacy behavior.
var legacyCounter = 1;
legacyCounter++;
console.log("Variables Exercise");
console.log({ universityName, currentSemester, legacyCounter });
if (true) {
    let blockScoped = "visible only in this block";
    var functionScoped = "visible outside this block";
    console.log(blockScoped);
}
console.log(functionScoped);
