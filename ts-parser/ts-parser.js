var tsFileStruct = require("ts-file-parser")
var fs = require("fs")

var filePath = process.argv[2];
var decls = fs.readFileSync(filePath).toString();
var jsonStructure = tsFileStruct.parseStruct(decls, {}, "");

console.log(JSON.stringify(jsonStructure));