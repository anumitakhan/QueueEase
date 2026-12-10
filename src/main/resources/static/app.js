const serviceSelect = document.getElementById('service');
async function loadServices(){
 const res=await fetch('/api/services'); const data=await res.json();
 serviceSelect.innerHTML=data.map(s=>`<option value="${s.id}">${s.name}</option>`).join('');
}
async function createToken(){
 const customerName=document.getElementById('name').value.trim();
 const serviceId=serviceSelect.value;
 const msg=document.getElementById('message');
 if(!customerName){msg.textContent='Please enter your name.';return;}
 const res=await fetch('/api/tokens',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({customerName,serviceId})});
 const data=await res.json();
 if(!res.ok){msg.textContent=data.message||'Could not create token.';return;}
 document.getElementById('ticket').classList.remove('hidden');
 document.getElementById('ticket').innerHTML=`<h2>Your Token: ${data.tokenNumber}</h2><p>Token ID: <b>${data.id}</b></p><p>Service: ${data.service}</p><p>Status: ${data.status}</p><p>Save your Token ID to track your position.</p>`;
 msg.textContent='Token generated successfully!';
}
async function trackToken(){
 const id=document.getElementById('trackId').value;
 const box=document.getElementById('tracking');
 if(!id){box.textContent='Enter your Token ID.';return;}
 const res=await fetch('/api/tokens/'+id); const d=await res.json();
 if(!res.ok){box.textContent=d.message||'Token not found.';return;}
 box.innerHTML=`<div class="ticket"><h3>${d.tokenNumber} — ${d.status}</h3><p>Name: ${d.customerName}</p><p>Service: ${d.service}</p><p>People ahead: ${d.peopleAhead??0}</p><p>Estimated wait: ${d.estimatedWaitMinutes??0} minutes</p></div>`;
}
loadServices();
