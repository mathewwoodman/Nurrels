const CACHE_NAME = 'slur-v3.4.0-cache';
const ASSETS = [
  './',
  './index.html',
  './words.js',
  './voice_map.js',
  './manifest.json',
  './fonts/slur_display_italic.ttf',
  './icons/slur-logo.png',
  './icons/slur_wordmark.png',
  './icons/mascot-plain.png',
  './icons/sprite_correct.png',
  './icons/sprite_incorrect.png',
  './icons/sprite_timer.png',
  './icons/dice_face_1.png',
  './icons/dice_face_2.png',
  './icons/dice_face_3.png',
  './icons/dice_face_4.png',
  './icons/mode_1v1.jpg',
  './icons/mode_teams.jpg',
  './icons/mode_freeplay.jpg',
  './icons/mode_solo.jpg',
  './icons/mode_mixtape.jpg',
  './icons/mode_freestyle.jpg',
  './icons/mode_traditional.jpg',
  './icons/mode_bomb.jpg',
  './icons/mode_karaoke.jpg',
  './icons/mode_taperot.jpg',
  './icons/mode_blitz.jpg',
  './icons/apple-touch-icon.png',
  './icons/icon-192.png',
  './icons/icon-512.png'
];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE_NAME).then((c) => c.addAll(ASSETS)).catch(() => {}));
  self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET') return;
  e.respondWith(
    fetch(e.request)
      .then((res) => {
        if (res.ok && e.request.url.startsWith(self.location.origin)) {
          const clone = res.clone();
          caches.open(CACHE_NAME).then((c) => c.put(e.request, clone));
        }
        return res;
      })
      .catch(() => caches.match(e.request))
  );
});
