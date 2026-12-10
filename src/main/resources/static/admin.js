const sel=document.getElementById('service');
async function init(){
 const r=await fetch('/api/services');const a=await r.json();
 sel.innerHTML=a.map(s=>`<option value="${s.id}">${s.name}</option>`).join('');
 await loadQueue();await loadSummary();
}
async function loadQueue(){
 const r=await fetch('/api/queue?serviceId='+sel.value);const a=await r.json();
 document.getElementById('queue').innerHTML=a.length?a.map(t=>`<div class="row"><b>${t.tokenNumber}</b> — ${t.customerName} <span>${t.status}</span></div>`).join(''):'<p>No customers waiting.</p>';
}
async function callNext(){
 const r=await fetch('/api/admin/next?serviceId='+sel.value,{method:'POST'});const d=await r.json();
 const box=document.getElementById('nowServing');
 if(!r.ok){box.textContent=d.message||'No waiting customers.';return;}
 box.innerHTML=`<h2>Now Serving: ${d.tokenNumber}</h2><p>${d.customerName} — ${d.service}</p><button class="secondary" onclick="completeToken(${d.id})">Mark Completed</button>`;
 await loadQueue();await loadSummary();
}
async function completeToken(id){
 await fetch('/api/admin/'+id+'/complete',{method:'POST'});
 document.getElementById('nowServing').textContent='Service completed.';
 await loadQueue();await loadSummary();
}
async function loadSummary(){
 const r=await fetch('/api/admin/summary');const d=await r.json();
 document.getElementById('summary').innerHTML=`<div><b>${d.waiting}</b><span>Waiting</span></div><div><b>${d.serving}</b><span>Serving</span></div><div><b>${d.completed}</b><span>Completed</span></div>`;
}
sel.addEventListener('change',loadQueue);init();
