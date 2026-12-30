/* Study progress on GitHub Pages. Local first, optional authenticated sync.
 * Public code and question metadata contain no user-specific progress.
 */
(function () {
  "use strict";
  const base = new URL("../../", document.currentScript.src);
  const labels = {not_started:"Not Started",in_progress:"In Progress",completed:"Completed"};
  const key = "handbook-study-v1";
  const url = new URL("assets/data/questions.json",base);
  const dashboardUrl = new URL("study-progress/",base).href;
  function readLocal(){try{return JSON.parse(localStorage.getItem(key)||"{}");}catch(e){return {};}}
  let questions=[], lookup=new Map(), statuses={}, resume=null, adapter=null, account=null;
  let warning="";
  function valid(v){return Object.hasOwn(labels,v)?v:"not_started";}
  function node(tag,cls,txt){const x=document.createElement(tag);if(cls)x.className=cls;if(txt!==undefined)x.textContent=txt;return x;}
  function link(txt,url,cls){const x=node("a",cls,txt);x.href=url;return x;}
  function getResume(data){
    if(!data||!lookup.has(+data.id))return null;
    const q=lookup.get(+data.id);
    return {id:+data.id,path:q.path,anchor:/^[\w-]{1,180}$/.test(data.anchor||"")?data.anchor:q.anchor};
  }
  function localSave(){
    try{localStorage.setItem(key,JSON.stringify({version:1,entries:statuses,resume:resume}));return true;}
    catch(e){warning="Browser storage unavailable; changes may not persist.";return false;}
  }
  function totals(list){
    const arr=list||questions;
    return {done:arr.filter(q=>valid(statuses[q.id])==="completed").length,
      started:arr.filter(q=>valid(statuses[q.id])==="in_progress").length,total:arr.length};
  }
  function qurl(q){return new URL(q.path+"#"+q.anchor,base).href;}
  function continueUrl(){return resume?new URL(resume.path+"#"+resume.anchor,base).href:(questions[0]?qurl(questions[0]):base.href);}
  function meter(done,total,title){
    const wrap=node("div","hb-meter"),track=node("div","hb-meter-track");
    track.setAttribute("role","progressbar");track.setAttribute("aria-label",title);
    track.setAttribute("aria-valuemin","0");track.setAttribute("aria-valuemax",String(total));
    track.setAttribute("aria-valuenow",String(done));
    const inner=node("div","hb-meter-fill");inner.style.width=(total?Math.round(done*100/total):0)+"%";
    track.append(inner);wrap.append(track,node("span","hb-meter-label",(total?Math.round(done*100/total):0)+"%"));return wrap;
  }
  function tell(message){warning=message;const el=document.getElementById("hb-notice");if(el)el.textContent=message;}
  async function writeStatus(id,status){
    const previous=statuses[id]||"not_started";
    statuses[id]=status;
    if(adapter&&account){
      try{await adapter.setStatus(id,status);}
      catch(e){statuses[id]=previous;tell("Could not save to your account: "+e.message);return false;}
    }else localSave();
    updateSmall();return true;
  }
  function selectStatus(id){
    const select=node("select","hb-status");select.setAttribute("aria-label","Study status for Q"+id);
    Object.keys(labels).forEach(k=>{const opt=node("option","",labels[k]);opt.value=k;select.append(opt);});
    select.value=valid(statuses[id]);
    select.addEventListener("change",async()=>{
      const value=select.value;select.disabled=true;
      const ok=await writeStatus(id,value);select.disabled=false;
      if(!ok)select.value=valid(statuses[id]);
      refreshDashboardCounters();
    });
    return select;
  }
  function updateSmall(){
    const n=totals();
    document.querySelectorAll("[data-hb-overall]").forEach(el=>el.textContent=n.done+"/"+n.total+" completed · "+n.started+" in progress");
    document.querySelectorAll("[data-hb-question]").forEach(el=>{
      const control=el.querySelector(".hb-status");
      if(control&&control!==document.activeElement)control.value=valid(statuses[+el.dataset.hbQuestion]);
    });
  }
  function refreshDashboardCounters(){
    const host=document.getElementById("hb-progress-dashboard");
    if(!host)return;
    const counts=host.querySelector(".hb-overview-counts"),m=host.querySelector(".hb-overview-meter");
    const t=totals();
    if(counts)counts.textContent=t.done+" completed · "+t.started+" in progress · "+(t.total-t.done-t.started)+" not started";
    if(m)m.replaceChildren(meter(t.done,t.total,"Overall handbook completion"));
    host.querySelectorAll("[data-hb-topic]").forEach(el=>{
      const subset=questions.filter(q=>q.group===el.dataset.hbTopic);
      const sum=totals(subset);
      const text=el.querySelector(".hb-topic-counts"),bar=el.querySelector(".hb-topic-meter");
      if(text)text.textContent=sum.done+"/"+sum.total+" completed";
      if(bar)bar.replaceChildren(meter(sum.done,sum.total,el.dataset.hbTopic));
    });
  }
  async function updateResume(id,anchor){
    if(!lookup.has(+id))return;
    const q=lookup.get(+id),value=getResume({id:id,anchor:anchor||q.anchor});
    if(!value||(resume&&resume.id===value.id&&resume.anchor===value.anchor))return;
    resume=value;
    if(adapter&&account){
      try{await adapter.setResume(value);}catch(e){console.warn("Resume sync failed:",e);}
    }else localSave();
  }
  function decorateChapter(){
    const main=document.querySelector(".md-content__inner");if(!main)return;
    // HLD case studies each have one Q264–Q278, but use design titles
    // rather than numbered Markdown headings. Add an accessible Q anchor.
    const relative=location.pathname.startsWith(base.pathname)
      ? location.pathname.slice(base.pathname.length) : "";
    const hld=questions.find(q=>q.id>=264&&q.id<=278&&q.path===relative);
    if(hld&&!main.querySelector("#q"+hld.id)){
      const h2=node("h2","","Q"+hld.id+". "+hld.title.split(":")[0]);
      h2.id="q"+hld.id;
      const first=main.querySelector("h1");
      if(first)first.insertAdjacentElement("afterend",h2);
    }
    const headings=[...main.querySelectorAll("h2,h3,h4")];
    const tracked=[];
    for(const h of headings){
      const match=/^Q0*(\d{1,3})\./i.exec(h.textContent.trim());if(!match)continue;
      const id=+match[1];if(!lookup.has(id)||h.querySelector(".hb-question-controls"))continue;
      const span=node("span","hb-question-controls");span.dataset.hbQuestion=id;
      span.append(node("span","hb-small-label","Study status:"),selectStatus(id));h.append(span);
      tracked.push({id:id,heading:h});
    }
    if(!tracked.length)return;
    if(!main.querySelector(".hb-page-summary")){
      const summary=node("section","hb-page-summary");summary.setAttribute("aria-label","Your study progress");
      const overall=node("span","","");overall.dataset.hbOverall="true";
      summary.append(node("strong","","Study tracker"),overall,link("View dashboard",dashboardUrl),link("Resume",continueUrl()));
      const h1=main.querySelector("h1");if(h1)h1.insertAdjacentElement("afterend",summary);
    }
    updateSmall();
    const chosenByHash=tracked.find(e=>e.heading.id===decodeURIComponent(location.hash.substring(1)));
    if(chosenByHash)updateResume(chosenByHash.id,chosenByHash.heading.id);
    if(!chosenByHash)updateResume(tracked[0].id,tracked[0].heading.id);
    // Each callback checks that the old page is still in the DOM after instant navigation.
    let timeout=null;
    const listener=()=>{
      if(timeout)clearTimeout(timeout);
      timeout=setTimeout(()=>{
        if(!main.isConnected){window.removeEventListener("scroll",listener);return;}
        let current=tracked[0];
        for(const item of tracked){if(item.heading.getBoundingClientRect().top<270)current=item;else break;}
        if(current)updateResume(current.id,current.heading.id);
      },400);
    };
    window.addEventListener("scroll",listener,{passive:true});
  }
  function backup(){
    const json=JSON.stringify({version:1,entries:statuses,resume:resume,exportedAt:new Date().toISOString()},null,2);
    const blob=new Blob([json],{type:"application/json"}),href=URL.createObjectURL(blob);
    const a=link("",href);a.download="java-handbook-progress.json";document.body.append(a);a.click();a.remove();
    setTimeout(()=>URL.revokeObjectURL(href),800);
  }
  async function restore(file){
    if(!file||file.size>1000000)return tell("Please choose a small JSON progress backup.");
    try{
      const data=JSON.parse(await file.text());
      if(data.version!==1||!data.entries||typeof data.entries!=="object")throw Error("Invalid backup format");
      if(account)return tell("Sign out before importing a local backup, or use the cloud import option.");
      statuses={};
      for(const [id,status] of Object.entries(data.entries))if(lookup.has(+id)&&Object.hasOwn(labels,status))statuses[id]=status;
      resume=getResume(data.resume);localSave();dashboard();tell("Backup restored.");
    }catch(e){tell("Could not restore backup: "+e.message);}
  }
  function authUI(host){
    const area=node("section","hb-auth");
    area.id="hb-auth";
    if(!adapter)area.append(node("strong","","Device-only progress"),node("p","","Works immediately in this browser. Secure cross-device login can be enabled by the site owner using Supabase Auth and row-level security."));
    else if(!account){
      const email=node("input","hb-email");email.type="email";email.placeholder="you@example.com";email.setAttribute("aria-label","Email for passwordless sign-in");
      const button=node("button","hb-btn","Email me a sign-in link");
      button.addEventListener("click",async()=>{
        if(!email.value||!email.checkValidity())return tell("Enter a valid email address.");
        button.disabled=true;
        try{await adapter.signIn(email.value,new URL("study-progress/",base).href);tell("Check your inbox for the sign-in link.");}
        catch(e){tell("Sign-in failed: "+e.message);}
        finally{button.disabled=false;}
      });
      area.append(node("strong","","Sign in for private sync"),node("p","","Passwordless login; saved questions are accessible only to your account."),email,button);
    }else{
      area.append(node("strong","","Signed in as "+(account.email||"user")));
      const signout=node("button","hb-btn hb-secondary","Sign out");
      signout.addEventListener("click",async()=>{try{await adapter.signOut();}catch(e){tell(e.message);}});
      const importBtn=node("button","hb-btn hb-secondary","Import browser progress into account");
      importBtn.addEventListener("click",async()=>{
        if(!confirm("Merge your local study statuses into this account? Matching cloud questions will be overwritten."))return;
        try{await adapter.importLocal(readLocal().entries||{});await setAccount(adapter,account);tell("Browser progress imported.");}
        catch(e){tell("Import failed: "+e.message);}
      });
      area.append(signout,importBtn);
    }
    host.append(area);
  }
  function dashboard(){
    const host=document.getElementById("hb-progress-dashboard");if(!host)return;host.replaceChildren();
    const n=totals(),overview=node("section","hb-overview");
    overview.append(node("h2","","Your progress"),node("p","hb-overview-counts",n.done+" completed · "+n.started+" in progress · "+(n.total-n.done-n.started)+" not started"));
    const track=node("div","hb-overview-meter");track.append(meter(n.done,n.total,"Overall handbook completion"));overview.append(track);
    const actions=node("div","hb-actions"),continueLink=link("▶ Continue where I left off",continueUrl(),"hb-btn");
    const exportBtn=node("button","hb-btn hb-secondary","Download progress");exportBtn.addEventListener("click",backup);
    actions.append(continueLink,exportBtn);
    if(!account){
      const file=node("input","hb-backup-input");file.type="file";file.accept=".json,application/json";
      file.setAttribute("aria-label","Import a study progress backup");
      file.addEventListener("change",()=>restore(file.files&&file.files[0]));
      actions.append(file);
    }
    overview.append(actions);host.append(overview);
    authUI(host);
    const notice=node("p","hb-notice",warning);notice.id="hb-notice";notice.setAttribute("role","status");host.append(notice);
    const filters=node("div","hb-filters");
    const search=node("input","hb-search");search.type="search";search.placeholder="Search all 486 questions";search.setAttribute("aria-label","Search study questions");
    const statusFilter=node("select","hb-filter");
    [["all","All statuses"],...Object.entries(labels)].forEach(pair=>{
      const o=node("option","",pair[1]);o.value=pair[0];statusFilter.append(o);
    });
    statusFilter.setAttribute("aria-label","Filter by study status");
    filters.append(search,statusFilter);host.append(filters);
    const list=node("div","hb-topic-list");host.append(list);
    const groups=new Map();
    questions.forEach(q=>{const name=q.group||q.topic||"Other";if(!groups.has(name))groups.set(name,[]);groups.get(name).push(q);});
    function draw(){
      list.replaceChildren();const query=search.value.toLowerCase().trim(),mode=statusFilter.value;
      for(const [group,all] of groups){
        const matching=all.filter(q=>(!query||("q"+q.id+" "+q.title+" "+q.topic).toLowerCase().includes(query))&&(mode==="all"||valid(statuses[q.id])===mode));
        if(!matching.length)continue;
        const details=node("details","hb-topic");details.dataset.hbTopic=group;
        details.open=!!query||mode!=="all"||all.some(q=>valid(statuses[q.id])==="in_progress");
        const sum=totals(all),summary=node("summary","",group+" · ");
        const counts=node("span","hb-topic-counts",sum.done+"/"+sum.total+" completed");
        summary.append(counts);details.append(summary);
        const bar=node("div","hb-topic-meter");bar.append(meter(sum.done,sum.total,group+" completion"));details.append(bar);
        const rows=node("div","hb-rows");
        matching.forEach(q=>{
          const row=node("div","hb-row");
          row.append(link("Q"+String(q.id).padStart(3,"0")+". "+q.title,qurl(q),"hb-q-link"),selectStatus(q.id));
          rows.append(row);
        });
        details.append(rows);list.append(details);
      }
      if(!list.childNodes.length)list.append(node("p","","No matching questions."));
    }
    search.addEventListener("input",draw);
    statusFilter.addEventListener("change",draw);
    list.addEventListener("change",ev=>{if(ev.target.matches(".hb-status"))setTimeout(()=>{draw();refreshDashboardCounters();},200);});
    draw();
  }
  function mount(){decorateChapter();dashboard();}
  async function setAccount(newAdapter,newAccount){
    adapter=newAdapter;account=newAccount;
    if(account&&adapter){
      try{
        const remote=await adapter.load();
        statuses={};
        (remote.entries||[]).forEach(row=>{if(lookup.has(row.question_id))statuses[row.question_id]=valid(row.status);});
        resume=getResume(remote.resume&&{id:remote.resume.question_id,anchor:remote.resume.last_anchor});
      }catch(e){tell("Private cloud progress unavailable: "+e.message);}
    }else{
      const local=readLocal();
      statuses={...((local.entries&&typeof local.entries==="object")?local.entries:{})};
      resume=getResume(local.resume);
    }
    mount();
  }
  async function start(){
    try{
      const response=await fetch(url,{cache:"no-cache"});if(!response.ok)throw Error("Missing progress question index");
      const manifest=await response.json();
      if(!Array.isArray(manifest.questions)||manifest.questions.length!==486)throw Error("Expected 486 questions");
      questions=manifest.questions;lookup=new Map(questions.map(q=>[q.id,q]));
      await setAccount(null,null);
      window.HBStudyProgress={setAccount:setAccount,refresh:mount,getLocal:readLocal};
      if(window.document$&&typeof window.document$.subscribe==="function")window.document$.subscribe(mount);
      window.dispatchEvent(new CustomEvent("hb-progress-ready"));
    }catch(e){
      console.error("Progress tracker unavailable",e);
      const x=document.getElementById("hb-progress-dashboard");if(x)x.textContent="Progress tracker unavailable: "+e.message;
    }
  }
  if(document.readyState==="loading")document.addEventListener("DOMContentLoaded",start,{once:true});else start();
})();