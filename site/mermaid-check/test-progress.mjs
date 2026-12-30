/* Browser-behavior smoke test for public Pages progress functionality. */
import { JSDOM } from "jsdom";
import { readFileSync } from "node:fs";
import { join } from "node:path";
import assert from "node:assert/strict";

const root = process.argv[2] || ".site-docs";
const data = JSON.parse(readFileSync(join(root,"assets/data/questions.json"),"utf8"));
const source = readFileSync("site/assets/javascripts/progress.js","utf8");
assert.equal(data.questions.length,486);
async function test(html,path) {
  const dom = new JSDOM(html,{
    url:"https://srinjay-hack.github.io/handbook/"+path,
    runScripts:"outside-only",pretendToBeVisual:true
  });
  Object.defineProperty(dom.window.document,"currentScript",{
    configurable:true,value:{src:"https://srinjay-hack.github.io/handbook/assets/javascripts/progress.js"}
  });
  dom.window.fetch = async () => ({ok:true,json:async()=>data});
  dom.window.eval(source);
  dom.window.document.dispatchEvent(new dom.window.Event("DOMContentLoaded"));
  await new Promise(resolve=>setTimeout(resolve,100));
  return dom;
}
const progress=await test(
  '<main class="md-content__inner"><h1>My Study Progress</h1><div id="hb-progress-dashboard">Loading</div></main>',
  "study-progress/"
);
assert(progress.window.document.querySelector(".hb-overview-counts")?.textContent.includes("0 completed"),"dashboard mounts");
assert(progress.window.document.querySelectorAll(".hb-topic").length>=5,"topic groups render");
assert(progress.window.document.querySelectorAll(".hb-status").length>=486,"all question controls available");
const first=progress.window.document.querySelector(".hb-status");
first.value="completed";
first.dispatchEvent(new progress.window.Event("change",{bubbles:true}));
await new Promise(resolve=>setTimeout(resolve,35));
assert.equal(JSON.parse(progress.window.localStorage.getItem("handbook-study-v1")).entries["1"],"completed");
progress.window.close();

const chapter=await test(
  '<main class="md-content__inner"><h1>Arrays</h1><h2 id="q279-maximum-subarray-sum">Q279. Maximum subarray sum</h2></main>',
  "chapters/14-dsa/01-arrays/"
);
assert(chapter.window.document.querySelector(".hb-question-controls .hb-status"),"chapter status control is visible");
assert(chapter.window.document.querySelector(".hb-page-summary"),"chapter summary is visible");
await new Promise(resolve=>setTimeout(resolve,50));
assert.equal(JSON.parse(chapter.window.localStorage.getItem("handbook-study-v1")).resume?.id,279);
chapter.window.close();
console.log("Study progress browser smoke test passed: dashboard, 486 statuses, local save, resume control.");
