const CACHE_NAME = 'quan-ly-tien-dien-v1';
const STATIC_ASSETS = [
  './offline.html',
  './assets/css/style.css?v=20261223-2',
  './assets/js/i18n.js?v=20261223-2',
  './assets/img/flag-vn.svg',
  './assets/img/flag-uk.svg',
  './assets/img/Logo-EVN-V-1.webp',
  './assets/js/pwa.js'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then((cache) => cache.addAll(STATIC_ASSETS))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) => Promise.all(
      keys.filter((key) => key !== CACHE_NAME).map((key) => caches.delete(key))
    )).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;

  const requestUrl = new URL(event.request.url);
  if (requestUrl.origin !== self.location.origin) return;

  const isStaticAsset = requestUrl.pathname.includes('/assets/');
  if (isStaticAsset) {
    event.respondWith(
      caches.match(event.request).then((cached) => cached || fetch(event.request).then((response) => {
        const copy = response.clone();
        caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
        return response;
      }))
    );
    return;
  }

  event.respondWith(
    fetch(event.request).catch(() => {
      if (event.request.mode === 'navigate') return caches.match('./offline.html');
      return Response.error();
    })
  );
});
