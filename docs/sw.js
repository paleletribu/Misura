const V='misura-mk3';
const FILES=['./','index.html','mappa.html','foto.html','altezze.html','ar.html','manifest.webmanifest','icona.svg','icon-192.png','icon-512.png','lib/leaflet.js','lib/leaflet.css','lib/leaflet-rotate.js','lib/images/marker-icon.png','lib/images/layers.png'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==V).map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
/* pagine: prima la rete (così si aggiorna da sola), cache se offline. Mappe e ricerche: sempre rete. */
self.addEventListener('fetch',e=>{
  const r=e.request,u=new URL(r.url);
  if(r.method!=='GET'||u.origin!==location.origin)return;
  e.respondWith(fetch(r).then(res=>{const c=res.clone();caches.open(V).then(ch=>ch.put(r,c));return res}).catch(()=>caches.match(r)));
});
