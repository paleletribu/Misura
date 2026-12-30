# Misura

App installabile (PWA) per misurare e disegnare su mappa satellitare e su foto.

- `docs/` pagine pubblicate con GitHub Pages: si aggiornano da sole, senza reinstallare
  - `mappa.html` mappa Esri girevole, misure di lunghezza e area, quadrati, rettangoli, cerchi, triangoli
  - `foto.html` misure e disegni su una foto, con scala dalla barra di Google Maps
  - `altezze.html` altezza di cose alte e lontane con telecamera e inclinazione (si imposta la propria altezza una volta, con animazione 3D che spiega come fare)
  - `sw.js` funzionamento offline delle pagine (le mappe servono internet)

  - `ar.html` realtà aumentata (WebXR): distanze, area e perimetro toccando punti su pavimento e muri; serve Chrome e un telefono con ARCore (non parte dentro l'APK, da lì si apre in Chrome)
- `app/` app Android (WebView sulle pagine pubblicate: si aggiorna da sola quando si aggiorna `docs/`)
- `.github/workflows/apk.yml` costruisce l'APK a ogni modifica di `app/` e lo pubblica nelle Release. Per firmare con la stessa chiave delle altre app serve il segreto `CHIAVE_FIRMA` (Settings > Secrets > Actions).

In arrivo: foto con carta di credito come scala, schermata Terra.

Nel deposito non va nessun dato personale e nessuna chiave.
