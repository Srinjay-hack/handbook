/* Optional secure account sync via Supabase Auth and PostgreSQL RLS.
 * Only a PUBLIC publishable/anon key belongs on GitHub Pages. Never put a
 * service_role key, database password or OAuth client secret in the site.
 * The handbook documentation remains public, even with authenticated progress.
 */
(function () {
  "use strict";
  const config = window.HANDBOOK_PROGRESS_AUTH || {};
  if (!config.supabaseUrl || !config.supabasePublishableKey) return;
  async function initialize() {
    try {
      const module = await import("https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2/+esm");
      const client = module.createClient(config.supabaseUrl, config.supabasePublishableKey, {
        auth: { persistSession: true, autoRefreshToken: true, detectSessionInUrl: true }
      });
      const api = {
        async load() {
          const { data: session, error: identityError } = await client.auth.getUser();
          if (identityError || !session.user) throw new Error("You must sign in first");
          const uid = session.user.id;
          const [all, last] = await Promise.all([
            client.from("study_progress").select("question_id,status").eq("user_id",uid),
            client.from("study_resume").select("question_id,last_anchor").eq("user_id",uid).maybeSingle()
          ]);
          if (all.error || last.error) throw new Error((all.error || last.error).message);
          return {entries:all.data||[],resume:last.data};
        },
        async setStatus(id,status) {
          const user=(await client.auth.getUser()).data.user;
          if(!user)throw new Error("Session expired; sign in again");
          const {error}=await client.from("study_progress").upsert({
            user_id:user.id,question_id:id,status:status,updated_at:new Date().toISOString()
          },{onConflict:"user_id,question_id"});
          if(error)throw new Error(error.message);
        },
        async setResume(info) {
          const user=(await client.auth.getUser()).data.user;
          if(!user)return;
          const {error}=await client.from("study_resume").upsert({
            user_id:user.id,question_id:info.id,last_path:info.path,
            last_anchor:info.anchor,updated_at:new Date().toISOString()
          },{onConflict:"user_id"});
          if(error)throw new Error(error.message);
        },
        async signIn(email,returnUrl) {
          const {error}=await client.auth.signInWithOtp({email:email,options:{emailRedirectTo:returnUrl}});
          if(error)throw new Error(error.message);
        },
        async signOut() {
          const {error}=await client.auth.signOut();
          if(error)throw new Error(error.message);
        },
        async importLocal(entries) {
          const user=(await client.auth.getUser()).data.user;
          if(!user)throw new Error("Sign-in required");
          const allowed=["not_started","in_progress","completed"],records=[];
          for(const [id,status] of Object.entries(entries||{})) {
            const n=Number(id);
            if(Number.isInteger(n)&&n>=1&&n<=486&&allowed.includes(status))
              records.push({user_id:user.id,question_id:n,status:status,updated_at:new Date().toISOString()});
          }
          for(let i=0;i<records.length;i+=100){
            const {error}=await client.from("study_progress").upsert(records.slice(i,i+100),{onConflict:"user_id,question_id"});
            if(error)throw new Error(error.message);
          }
        }
      };
      const {data,error}=await client.auth.getUser();
      if(error) console.warn("No current study-progress session:",error.message);
      await window.HBStudyProgress.setAccount(api,data&&data.user||null);
      client.auth.onAuthStateChange((event,session)=>{
        if(!["SIGNED_IN","SIGNED_OUT","USER_UPDATED"].includes(event))return;
        // Do not request Supabase data inline inside its auth-state callback.
        setTimeout(()=>window.HBStudyProgress.setAccount(api,session&&session.user||null),0);
      });
    }catch(error){
      console.warn("Secure sync unavailable; browser-only progress is still usable:",error);
    }
  }
  if(window.HBStudyProgress)initialize();
  else window.addEventListener("hb-progress-ready",initialize,{once:true});
})();