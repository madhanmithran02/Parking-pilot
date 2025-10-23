// RideZone - Bike & Car Parking Hub (Client-side demo using localStorage)
(function(){
  const GRACE_MINUTES = 10;
  const FINE_PER_HOUR = 50; // INR
  const TOTAL_SLOTS = 200;

  // helper: storage
  const store = {
    get(key){ try{return JSON.parse(localStorage.getItem(key)||'null')}catch(e){return null} },
    set(key,val){ localStorage.setItem(key,JSON.stringify(val)) }
  };

  // initialize areas if missing
  function initData(){
    if(!store.get('areas')){
      // create 3 parking zones
      const areas = [
        { id:'A', name:'🚗 Car Zone Alpha', capacity:80, slots:[], type:'car' },
        { id:'B', name:'🏍️ Bike Zone Beta', capacity:70, slots:[], type:'bike' },
        { id:'C', name:'🚙 Mixed Zone Gamma', capacity:50, slots:[], type:'mixed' }
      ];
      areas.forEach(a=>{
        for(let i=1;i<=a.capacity;i++) a.slots.push({ number:i, occupied:false, reserved:false });
      });
      store.set('areas', areas);
    }
    if(!store.get('users')) store.set('users', []);
    if(!store.get('reservations')) store.set('reservations', []);
    if(!store.get('feedback')) store.set('feedback', []);
  }

  // DOM refs
  const $ = s=>document.querySelector(s);
  const $$ = s=>document.querySelectorAll(s);

  // views
  const dashboardView = $('#dashboard');

  function show(view){ document.querySelectorAll('.view').forEach(v=>v.classList.add('hidden')); view.classList.remove('hidden'); }

  // No authentication needed - simplified version
  let currentUser = { id: 'guest', name: 'Guest User', vehicleReg: '' };

  // render areas
  function loadDashboard(){
    const areas = store.get('areas')||[]; const container = $('#areas'); container.innerHTML='';
    areas.forEach(a=>{
      const el = document.createElement('div'); el.className='area-card'; 
      const icon = a.type === 'car' ? '🚗' : a.type === 'bike' ? '🏍️' : '🅿️';
      el.innerHTML = `<strong>${a.name}</strong><div style="margin:0.5rem 0">Capacity: <strong>${a.capacity}</strong></div><div style="color:#10b981;font-weight:600">Available: ${availableCount(a)}</div><div style="margin-top:0.8rem"><button data-id="${a.id}" class="btn-select">Select Zone</button></div>`;
      container.appendChild(el);
    });
    $$('.btn-select').forEach(b=>b.addEventListener('click', ()=>selectArea(b.dataset.id)));
    renderReservations(); renderAudit();
  }

  function availableCount(area){ return area.slots.filter(s=>!s.occupied && !s.reserved).length }

  let selectedArea = null;
  function selectArea(id){ const areas = store.get('areas'); selectedArea = areas.find(a=>a.id===id); $('#selected-area-name').textContent = selectedArea.name; renderSlots(); }

  function renderSlots(){
    const grid = $('#slot-grid'); grid.innerHTML=''; if(!selectedArea) return;
    selectedArea.slots.forEach(s=>{
      const slot = document.createElement('div'); slot.className='slot '+(s.occupied?'occupied':(s.reserved?'reserved':'available'));
      slot.textContent = s.number; slot.dataset.number = s.number;
      slot.addEventListener('click', ()=>openReserve(s)); grid.appendChild(slot);
    });
  }

  function openReserve(slot){ $('#reserve-slot-number').textContent = slot.number; $('#reserve-panel').classList.remove('hidden'); const f = $('#reserve-form'); f.vehicleReg.value = currentUser.vehicleReg || ''; }
  $('#cancel-reserve').addEventListener('click', ()=>$('#reserve-panel').classList.add('hidden'));

  // reservation logic
  $('#reserve-form').addEventListener('submit', (ev)=>{
    ev.preventDefault(); const values = Object.fromEntries(new FormData(ev.target).entries());
    const start = new Date(values.startAt); const end = new Date(values.endAt);
    if(end <= start) return alert('End time must be after start time');
    // check overlap for user
    const reservations = store.get('reservations')||[];
    const overlapping = reservations.find(r=>r.userId===currentUser.id && ((new Date(r.startAt) < end && new Date(r.endAt) > start) && r.status!=='completed' && r.status!=='cancelled'));
    if(overlapping) return alert('You have an overlapping reservation');

    // mark slot reserved
    const slotNumber = Number($('#reserve-slot-number').textContent);
    const areas = store.get('areas'); const area = areas.find(a=>a.id===selectedArea.id);
    const slot = area.slots.find(s=>s.number===slotNumber);
    if(slot.occupied || slot.reserved) return alert('Slot not available');
    slot.reserved = true; store.set('areas', areas);

    const qrId = 'qr_'+Date.now()+'_'+Math.random().toString(36).slice(2,9);
    const reservation = { id:'r'+Date.now(), userId: currentUser.id, areaId: area.id, slotNumber, vehicleReg: values.vehicleReg, vehicleType: values.vehicleType, startAt: start.toISOString(), endAt: end.toISOString(), qrId, status:'reserved', createdAt: new Date().toISOString(), audit: [{ts:new Date().toISOString(), action:'reserved'}] };
    reservations.push(reservation); store.set('reservations', reservations);
    $('#reserve-panel').classList.add('hidden'); loadDashboard(); showQR(reservation);
  });

  function renderReservations(){
    const list = $('#reservations-list'); list.innerHTML=''; const reservations = store.get('reservations')||[];
    const mine = reservations.filter(r=>r.userId===currentUser.id);
    if(!mine.length) list.innerHTML='<em style="color:#999">No active reservations yet. Book your spot now!</em>';
    mine.forEach(r=>{
      const vehicleIcon = r.vehicleType === 'car' ? '🚗' : r.vehicleType === 'bike' ? '🏍️' : r.vehicleType === 'suv' ? '🚙' : '🛵';
      const div = document.createElement('div'); div.className='res-row panel';
      div.innerHTML = `<div><strong>${vehicleIcon} Spot ${r.slotNumber} - Zone ${r.areaId}</strong><div style="font-size:0.9rem;color:#666;margin-top:0.3rem">${new Date(r.startAt).toLocaleString()} → ${new Date(r.endAt).toLocaleString()}</div><div style="margin-top:0.3rem"><span style="background:#fef3c7;padding:0.2rem 0.6rem;border-radius:6px;font-size:0.85rem;font-weight:600">Status: ${r.status}</span> <span style="color:#ef4444;font-weight:600">Fine: ₹${r.fineAmount||0}</span></div></div><div><button data-id="${r.id}" class="btn-view">View QR</button> <button data-id="${r.id}" class="btn-cancel secondary">Cancel</button></div>`;
      list.appendChild(div);
    });
    $$('.btn-view').forEach(b=>b.addEventListener('click', ()=>{ const id=b.dataset.id; const r=(store.get('reservations')||[]).find(x=>x.id===id); showQR(r); }));
    $$('.btn-cancel').forEach(b=>b.addEventListener('click', ()=>{ if(!confirm('Cancel this reservation?')) return; cancelReservation(b.dataset.id); }));
  }

  function cancelReservation(id){ const reservations = store.get('reservations')||[]; const r = reservations.find(x=>x.id===id); if(!r) return; if(r.status!=='reserved') return alert('Can only cancel reserved bookings'); r.status='cancelled'; r.audit.push({ts:new Date().toISOString(), action:'cancelled'}); store.set('reservations', reservations);
    // free slot
    const areas = store.get('areas'); const area = areas.find(a=>a.id===r.areaId); const slot = area.slots.find(s=>s.number===r.slotNumber); if(slot) slot.reserved=false; store.set('areas', areas); loadDashboard();
  }

  // QR view and simulate entry/exit
  let currentReservation = null;
  function showQR(reservation){ currentReservation = reservation; $('#qr-panel').classList.remove('hidden'); $('#qrcode').innerHTML=''; new QRCode(document.getElementById('qrcode'), { text: JSON.stringify({ qrId: reservation.qrId, reservationId: reservation.id }), width: 180, height: 180 }); }

  // simulate entry
  $('#btn-simulate-entry').addEventListener('click', ()=>{
    if(!currentReservation) return alert('No reservation selected');
    const reservations = store.get('reservations')||[]; const r = reservations.find(x=>x.id===currentReservation.id);
    if(!r) return alert('Reservation not found');
    if(r.status==='active') return alert('Already entered');
    r.enteredAt = new Date().toISOString(); r.status='active'; r.audit.push({ts:new Date().toISOString(), action:'entered'});
    // mark slot occupied
    const areas = store.get('areas'); const area = areas.find(a=>a.id===r.areaId); const slot = area.slots.find(s=>s.number===r.slotNumber); if(slot){ slot.occupied=true; slot.reserved=false; }
    store.set('areas', areas); store.set('reservations', reservations); loadDashboard(); alert('✅ Entry recorded! Welcome to RideZone.');
  });

  // simulate exit
  $('#btn-simulate-exit').addEventListener('click', ()=>{
    if(!currentReservation) return alert('No reservation selected');
    const reservations = store.get('reservations')||[]; const r = reservations.find(x=>x.id===currentReservation.id);
    if(!r) return alert('Reservation not found');
    if(r.status!=='active') return alert('Reservation not active');
    r.exitedAt = new Date().toISOString(); r.status='completed'; r.audit.push({ts:new Date().toISOString(), action:'exited'});
    // compute fine
    const endReserved = new Date(r.endAt);
    const exited = new Date(r.exitedAt);
    const graceEnd = new Date(endReserved.getTime() + GRACE_MINUTES*60000);
    let fine = 0;
    if(exited > graceEnd){
      const msLate = exited - graceEnd; const hoursLate = Math.ceil(msLate / (1000*60*60)); fine = hoursLate * FINE_PER_HOUR;
    }
    r.fineAmount = fine; store.set('reservations', reservations);
    // free slot
    const areas = store.get('areas'); const area = areas.find(a=>a.id===r.areaId); const slot = area.slots.find(s=>s.number===r.slotNumber); if(slot){ slot.occupied=false; slot.reserved=false; }
    store.set('areas', areas); loadDashboard(); alert(`✅ Exit recorded! ${fine > 0 ? '⚠️ Late exit fine: ₹'+fine : 'Thank you for parking with RideZone!'}`);
  });

  // feedback
  $('#feedback-form').addEventListener('submit', (ev)=>{
    ev.preventDefault(); const values = Object.fromEntries(new FormData(ev.target).entries()); const f = { id:'f'+Date.now(), userId: currentUser.id||null, rating: Number(values.rating), comment: values.comment, ts: new Date().toISOString() };
    const arr = store.get('feedback')||[]; arr.push(f); store.set('feedback', arr); ev.target.reset(); alert('✅ Thanks for your feedback! We appreciate it.'); renderAudit();
  });

  // audit (simple)
  function renderAudit(){ const a = $('#audit-log'); if(!a) return; const reservations = store.get('reservations')||[]; const feedback = store.get('feedback')||[]; a.innerHTML = '<h4>Recent Reservations</h4>' + reservations.slice(-10).reverse().map(r=>`<div>${r.id} - ${r.areaId}/${r.slotNumber} - ${r.status} - ${r.fineAmount||0}</div>`).join('') + '<h4>Feedback</h4>' + feedback.slice(-10).reverse().map(f=>`<div>${f.ts} - ${f.rating} - ${f.comment}</div>`).join(''); }

  // boot
  initData(); loadDashboard(); show(dashboardView);

})();
