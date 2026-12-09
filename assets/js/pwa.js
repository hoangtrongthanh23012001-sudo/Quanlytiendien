(() => {
  const installButton = document.createElement('button');
  let deferredPrompt = null;

  installButton.type = 'button';
  installButton.className = 'pwa-install-button';
  installButton.textContent = 'Cài ứng dụng';
  installButton.setAttribute('aria-label', 'Cài ứng dụng quản lý tiền điện');
  installButton.hidden = true;
  document.body.appendChild(installButton);

  window.addEventListener('beforeinstallprompt', (event) => {
    event.preventDefault();
    deferredPrompt = event;
    installButton.hidden = false;
  });

  installButton.addEventListener('click', async () => {
    if (!deferredPrompt) return;
    deferredPrompt.prompt();
    await deferredPrompt.userChoice;
    deferredPrompt = null;
    installButton.hidden = true;
  });

  window.addEventListener('appinstalled', () => {
    deferredPrompt = null;
    installButton.hidden = true;
  });

  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch((error) => {
        console.warn('Không thể đăng ký PWA service worker:', error);
      });
    });
  }
})();
