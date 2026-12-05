const fs = require('fs');
const vm = require('vm');
const assert = require('assert/strict');
const handlers = {};
const removed = [];
let fetched = 0;
const cache = { addAll: async assets => assert.deepEqual(Array.from(assets), ['index.html','webApp.js']), match: async key => key === 'https://example.test/medicine/index.html' ? 'cached shell' : undefined };
const script = fs.readFileSync('webApp/src/offline/service-worker.js','utf8').replace('__ASSETS__', '["index.html","webApp.js"]').replace('__VERSION__','test');
vm.runInNewContext(script, {
  URL,
  self: { registration: {scope:'https://example.test/medicine/'}, clients:{claim:async()=>{}}, addEventListener:(name, fn)=>handlers[name]=fn },
  caches:{open:async()=>cache, keys:async()=>['medicine:https://example.test/medicine/:old','unrelated-cache'],delete:async name=>removed.push(name)},
  fetch: async()=>{fetched++;return 'network';},
});
(async()=>{
 let pending;
 handlers.install({waitUntil:p=>pending=p});await pending;
 handlers.activate({waitUntil:p=>pending=p});await pending;
 assert.deepEqual(removed,['medicine:https://example.test/medicine/:old']);
 handlers.fetch({request:{method:'GET',url:'https://example.test/medicine/',mode:'navigate'},respondWith:p=>pending=p});
 assert.equal(await pending,'cached shell');assert.equal(fetched,0);
 handlers.fetch({request:{method:'GET',url:'https://example.test/medicine/missing.js',mode:'cors'},respondWith:p=>pending=p});
 assert.equal(await pending,'network');assert.equal(fetched,1);
 handlers.fetch({request:{method:'GET',url:'https://eutils.ncbi.nlm.nih.gov/',mode:'cors'},respondWith:()=>assert.fail('PubMed intercepted')});
 console.log('Service worker: 5 checks passed');
})().catch(error=>{console.error(error);process.exitCode=1;});
