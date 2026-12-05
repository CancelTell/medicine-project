const assets = __ASSETS__;
const prefix = 'medicine:' + self.registration.scope + ':';
const cacheName = prefix + '__VERSION__';

self.addEventListener('install', event => {
    event.waitUntil(caches.open(cacheName).then(cache => cache.addAll(assets)));
});

self.addEventListener('activate', event => {
    event.waitUntil((async () => {
        for (const name of await caches.keys()) {
            if (name.startsWith(prefix) && name !== cacheName) await caches.delete(name);
        }
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', event => {
    const request = event.request;
    if (request.method !== 'GET' || !request.url.startsWith(self.registration.scope)) return;
    event.respondWith((async () => {
        const cache = await caches.open(cacheName);
        const key = request.mode === 'navigate'
            ? new URL('index.html', self.registration.scope).href
            : request;
        return (await cache.match(key)) || fetch(request);
    })());
});
