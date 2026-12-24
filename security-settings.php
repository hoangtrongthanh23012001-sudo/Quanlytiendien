<?php
session_start();
if (!isset($_SESSION['user'])) {
    header('Location: login.html');
    exit;
}
$userRole = strtolower(trim((string) ($_SESSION['user']['quyen'] ?? '')));
$homeUrl = $userRole === 'admin' ? 'admin.html' : 'customer.php';
?>
<!doctype html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Cài đặt bảo mật - Quản lý tiền điện</title>
  <link rel="stylesheet" href="assets/css/style.css?v=20261223-2">
  <script src="https://cdn.jsdelivr.net/npm/face-api.js@0.22.2/dist/face-api.min.js"></script>
  <style>
    .security-settings-page {
      --security-ink: #12304a;
      --security-muted: #61758a;
      --security-teal: #087f75;
      --security-teal-soft: #eaf7f4;
      background:
        radial-gradient(ellipse at 12% 0%, rgba(196, 224, 245, .5), transparent 34rem),
        #f4f8fc;
      color: var(--security-ink);
    }
    .security-settings-page .site-header {
      border-bottom: 0;
      box-shadow: 0 5px 20px rgba(24, 53, 82, .08);
    }
    .security-settings-page .site-header::after {
      height: 3px;
      background: linear-gradient(90deg, #0b8178 0 58%, #fb7a19 58% 100%);
    }
    .security-settings-page .header-top {
      background: rgba(224, 238, 250, .96);
    }
    .security-settings-page .header-top-inner {
      min-height: 76px;
    }
    .security-settings-page .btn-secondary {
      border-radius: 999px;
      padding: 10px 18px;
      font-size: 13px;
      font-weight: 700;
      box-shadow: 0 5px 14px rgba(31, 48, 69, .12);
    }
    .security-page {
      width: 100%;
      max-width: 1000px;
      margin: clamp(32px, 5vw, 56px) auto 76px;
      flex: 1 0 auto;
    }
    .security-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 24px;
      margin: 0 auto 24px;
      max-width: 900px;
    }
    .security-kicker {
      display: inline-flex;
      align-items: center;
      gap: 9px;
      margin: 0 0 9px;
      color: #b45309;
      font-size: 11px;
      font-weight: 800;
      letter-spacing: .15em;
      text-transform: uppercase;
    }
    .security-kicker::before {
      width: 24px;
      height: 2px;
      background: #f97316;
      content: "";
    }
    .security-header h1 {
      margin: 0 0 8px;
      color: var(--security-ink);
      font-size: clamp(30px, 4vw, 40px);
      letter-spacing: -.035em;
      line-height: 1.12;
    }
    .security-header p {
      margin: 0;
      color: var(--security-muted);
      font-size: 14px;
      line-height: 1.6;
    }
    .security-header .btn {
      flex: 0 0 auto;
      white-space: nowrap;
    }
    .security-card {
      position: relative;
      max-width: 900px;
      margin: 0 auto;
      overflow: hidden;
      padding: clamp(22px, 4vw, 38px);
      border: 1px solid #dce7f0;
      border-radius: 22px;
      background: rgba(255, 255, 255, .96);
      box-shadow: 0 22px 60px rgba(24, 53, 82, .11);
    }
    .security-card::before {
      position: absolute;
      inset: 0 0 auto;
      height: 4px;
      background: linear-gradient(90deg, #0b8178 0 58%, #fb7a19 58% 100%);
      content: "";
    }
    .security-account {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 22px;
      padding: 16px 18px;
      border: 1px solid #d5ebe6;
      border-radius: 15px;
      background: linear-gradient(110deg, #eff9f7, #f7fbfd);
    }
    .security-account-mark {
      display: grid;
      width: 46px;
      height: 46px;
      flex: 0 0 46px;
      place-items: center;
      border-radius: 14px;
      background: var(--security-teal);
      box-shadow: 0 7px 16px rgba(8, 127, 117, .2);
      color: #fff;
      font-size: 21px;
      font-weight: 800;
    }
    .security-account-copy {
      min-width: 0;
      flex: 1;
    }
    .security-account strong,
    .security-account-copy span {
      display: block;
    }
    .security-account strong {
      color: var(--security-ink);
      font-size: 14px;
    }
    .security-account-copy span {
      margin-top: 4px;
      overflow-wrap: anywhere;
      color: var(--security-muted);
      font-size: 12px;
    }
    .security-account-badge {
      display: inline-flex;
      flex: 0 0 auto;
      align-items: center;
      padding: 7px 10px;
      border: 1px solid #c9e6df;
      border-radius: 999px;
      background: #fff;
      color: #087f5b;
      font-size: 11px;
      font-weight: 800;
    }
    .security-options {
      display: grid;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      gap: 14px;
    }
    .security-option {
      position: relative;
      display: flex;
      min-width: 0;
      min-height: 92px;
      align-items: center;
      gap: 14px;
      padding: 17px;
      border: 1px solid #dce6ef;
      border-radius: 15px;
      background: #fff;
      color: var(--security-ink);
      text-align: left;
      cursor: pointer;
      transition: border-color .18s ease, box-shadow .18s ease, background .18s ease, transform .18s ease;
    }
    .security-option::after {
      position: absolute;
      top: 16px;
      right: 16px;
      width: 9px;
      height: 9px;
      border: 1px solid #b7c7d5;
      border-radius: 50%;
      content: "";
    }
    .security-option:hover {
      transform: translateY(-2px);
      border-color: #9dcfc7;
      box-shadow: 0 10px 22px rgba(8, 127, 117, .09);
    }
    .security-option:focus-visible,
    .security-eye:focus-visible,
    .security-settings-page .btn:focus-visible {
      outline: 3px solid rgba(8, 127, 117, .28);
      outline-offset: 3px;
    }
    .security-option.active {
      border-color: var(--security-teal);
      background: var(--security-teal-soft);
      box-shadow: inset 4px 0 var(--security-teal);
    }
    .security-option.active::after {
      border-color: var(--security-teal);
      background: var(--security-teal);
      box-shadow: 0 0 0 4px #d4eee9;
    }
    .security-option-icon {
      display: grid;
      width: 44px;
      height: 44px;
      flex: 0 0 44px;
      place-items: center;
      border-radius: 13px;
      background: #e3f2ef;
      color: var(--security-teal);
    }
    .security-option-icon svg {
      width: 22px;
      height: 22px;
      fill: none;
      stroke: currentColor;
      stroke-linecap: round;
      stroke-linejoin: round;
      stroke-width: 1.8;
    }
    .security-option strong,
    .security-option small {
      display: block;
      padding-right: 10px;
    }
    .security-option strong {
      font-size: 14px;
    }
    .security-option small {
      margin-top: 5px;
      color: var(--security-muted);
      font-size: 12px;
      line-height: 1.5;
    }
    .security-flow {
      display: none;
      margin-top: 26px;
      padding: 25px 3px 1px;
      border-top: 1px solid #e5edf3;
      animation: security-reveal .22s ease-out;
    }
    .security-flow.active {
      display: block;
    }
    .security-flow h2 {
      margin: 0 0 7px;
      color: var(--security-ink);
      font-size: 22px;
      letter-spacing: -.02em;
    }
    .security-flow > p {
      margin: 0 0 20px;
      color: var(--security-muted);
      font-size: 13px;
      line-height: 1.6;
    }
    .security-form-grid {
      display: grid;
      max-width: 720px;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      gap: 18px;
    }
    .security-field {
      display: flex;
      min-width: 0;
      flex-direction: column;
      gap: 8px;
    }
    .security-field.full {
      grid-column: 1 / -1;
    }
    .security-field label {
      color: #304c63;
      font-size: 12px;
      font-weight: 700;
    }
    .security-field input {
      width: 100%;
      min-height: 46px;
      padding: 11px 14px;
      border: 1px solid #d1dee8;
      border-radius: 10px;
      outline: none;
      background: #fbfdff;
      color: var(--security-ink);
      font: inherit;
      font-size: 13px;
      transition: border-color .18s ease, box-shadow .18s ease, background .18s ease;
    }
    .security-field input::placeholder {
      color: #94a3b3;
    }
    .security-field input:focus {
      border-color: var(--security-teal);
      background: #fff;
      box-shadow: 0 0 0 3px rgba(8, 127, 117, .12);
    }
    .security-password-wrap {
      position: relative;
    }
    .security-password-wrap input {
      padding-right: 48px;
    }
    .security-eye {
      position: absolute;
      top: 5px;
      right: 5px;
      display: grid;
      width: 36px;
      height: 36px;
      min-height: 36px;
      place-items: center;
      border: 0;
      border-radius: 8px;
      background: transparent;
      color: #60758a;
      cursor: pointer;
      font-size: 15px;
    }
    .security-eye:hover {
      background: #edf4f7;
      color: var(--security-teal);
    }
    .security-strength {
      height: 6px;
      margin-top: 8px;
      overflow: hidden;
      border-radius: 99px;
      background: #e7edf2;
    }
    .security-strength span {
      display: block;
      width: 0;
      height: 100%;
      border-radius: inherit;
      background: #dc2626;
      transition: width .2s ease, background .2s ease;
    }
    .security-hint {
      margin: 6px 0 0;
      color: #718398;
      font-size: 11px;
      line-height: 1.5;
    }
    .security-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      margin-top: 20px;
    }
    .security-actions .btn {
      min-height: 44px;
      padding: 11px 19px;
      border-radius: 10px;
      font-size: 13px;
      font-weight: 700;
      box-shadow: 0 7px 16px rgba(255, 107, 0, .16);
    }
    .security-actions .btn:disabled {
      cursor: wait;
      opacity: .65;
    }
    .security-status {
      min-height: 22px;
      margin: 13px 0 0;
      color: var(--security-muted);
      font-size: 13px;
      font-weight: 700;
      line-height: 1.5;
    }
    .security-status.ok {
      color: #087f5b;
    }
    .security-status.error {
      color: #c92a2a;
    }
    .face-status-line {
      display: flex;
      align-items: center;
      gap: 10px;
      margin: 0 0 18px;
      color: var(--security-muted);
      font-size: 13px;
    }
    .face-status-dot {
      width: 10px;
      height: 10px;
      flex: 0 0 10px;
      border-radius: 50%;
      background: #94a3b8;
    }
    .face-status-dot.active {
      background: #0b9a6e;
      box-shadow: 0 0 0 4px #d8f3e9;
    }
    .face-history {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      margin-bottom: 20px;
      padding: 15px 17px;
      border: 1px solid #dce8f0;
      border-radius: 13px;
      background: #f6f9fc;
    }
    .face-history[hidden],
    .face-scan-form[hidden] {
      display: none;
    }
    .face-history-label {
      margin: 0 0 4px;
      color: #304c63;
      font-size: 12px;
      font-weight: 700;
    }
    .face-history-value {
      margin: 0;
      color: var(--security-muted);
      font-size: 13px;
    }
    .face-history .security-actions {
      margin-top: 0;
    }
    .security-camera {
      display: block;
      width: 100%;
      max-width: 560px;
      aspect-ratio: 16 / 10;
      margin: 18px 0 0;
      border: 5px solid #e5eef3;
      border-radius: 16px;
      background: #101c30;
      box-shadow: 0 16px 30px rgba(16, 42, 67, .14);
      object-fit: cover;
    }
    @keyframes security-reveal {
      from { opacity: 0; transform: translateY(5px); }
      to { opacity: 1; transform: none; }
    }
    @media (max-width: 640px) {
      .security-settings-page .header-top-inner {
        min-height: 68px;
      }
      .security-page {
        margin-top: 28px;
        margin-bottom: 48px;
      }
      .security-header {
        align-items: flex-start;
        flex-direction: column;
        gap: 16px;
      }
      .security-header .btn {
        width: 100%;
      }
      .security-card {
        padding: 22px 18px;
        border-radius: 18px;
      }
      .security-account {
        gap: 12px;
        padding: 14px;
      }
      .security-account-badge {
        display: none;
      }
      .security-options,
      .security-form-grid {
        grid-template-columns: 1fr;
      }
      .security-option {
        min-height: 78px;
        padding: 14px;
      }
      .security-field.full {
        grid-column: auto;
      }
      .security-flow {
        padding-right: 0;
        padding-left: 0;
      }
      .face-history {
        align-items: flex-start;
        flex-direction: column;
      }
    }
    @media (prefers-reduced-motion: reduce) {
      .security-option,
      .security-field input,
      .security-strength span {
        transition: none;
      }
      .security-flow {
        animation: none;
      }
    }
  </style>
</head>
<body class="security-settings-page">
  <header class="site-header">
    <div class="header-top">
      <div class="container header-top-inner">
        <a class="brand-left" href="<?= htmlspecialchars($homeUrl, ENT_QUOTES, 'UTF-8') ?>">
          <img src="assets/img/Logo-EVN-V-1.webp" alt="EVN">
          <div class="brand-text"><div class="brand-title">TẬP ĐOÀN ĐIỆN LỰC VIỆT NAM</div><div class="brand-sub">CÀI ĐẶT TÀI KHOẢN</div></div>
        </a>
        <a class="btn btn-secondary" href="logout.php">Đăng xuất</a>
      </div>
    </div>
  </header>

  <main class="container security-page">
    <div class="security-header">
      <div><p class="security-kicker">Trung tâm tài khoản</p><h1>Cài đặt bảo mật</h1><p>Kiểm soát cách tài khoản được bảo vệ và truy cập.</p></div>
      <a class="btn btn-secondary" href="<?= htmlspecialchars($homeUrl, ENT_QUOTES, 'UTF-8') ?>">Quay lại</a>
    </div>
    <section class="security-card">
      <div class="security-account">
        <span class="security-account-mark" aria-hidden="true">✓</span>
        <div class="security-account-copy">
          <strong>Tài khoản đang được bảo vệ</strong>
          <span><?= htmlspecialchars($_SESSION['user']['hovaten'] ?? $_SESSION['user']['maKH'] ?? 'Người dùng', ENT_QUOTES, 'UTF-8') ?> · <?= htmlspecialchars($_SESSION['user']['maKH'] ?? '', ENT_QUOTES, 'UTF-8') ?></span>
        </div>
        <span class="security-account-badge">Đang hoạt động</span>
      </div>
      <div class="security-options">
        <button class="security-option active" type="button" data-flow="passwordFlow" aria-controls="passwordFlow" aria-selected="true">
          <span class="security-option-icon" aria-hidden="true"><svg viewBox="0 0 24 24"><rect x="4" y="10" width="16" height="11" rx="2"></rect><path d="M8 10V7a4 4 0 0 1 8 0v3"></path><path d="M12 14v3"></path></svg></span>
          <span><strong>Đổi mật khẩu</strong><small>Cập nhật thông tin đăng nhập định kỳ</small></span>
        </button>
        <button class="security-option" type="button" data-flow="faceFlow" aria-controls="faceFlow" aria-selected="false">
          <span class="security-option-icon" aria-hidden="true"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"></circle><path d="M9 10h.01M15 10h.01M8.5 15a5 5 0 0 0 7 0"></path></svg></span>
          <span><strong>Đăng nhập bằng khuôn mặt</strong><small>Thiết lập xác thực nhanh trên thiết bị này</small></span>
        </button>
      </div>

      <div id="passwordFlow" class="security-flow active">
        <h2>Đổi mật khẩu</h2>
        <p>Dùng mật khẩu mạnh và không trùng với các tài khoản khác của bạn.</p>
        <form id="customerPasswordForm">
        <div class="security-form-grid">
          <div class="security-field full"><label for="customerSecurityCurrentPassword">Mật khẩu hiện tại</label><div class="security-password-wrap"><input id="customerSecurityCurrentPassword" type="password" autocomplete="current-password" placeholder="Nhập mật khẩu hiện tại"><button class="security-eye" type="button" data-target="customerSecurityCurrentPassword" aria-label="Hiện mật khẩu">◉</button></div></div>
          <div class="security-field"><label for="customerSecurityNewPassword">Mật khẩu mới</label><div class="security-password-wrap"><input id="customerSecurityNewPassword" type="password" autocomplete="new-password" placeholder="Tối thiểu 6 ký tự"><button class="security-eye" type="button" data-target="customerSecurityNewPassword" aria-label="Hiện mật khẩu">◉</button></div><div class="security-strength"><span id="securityPasswordStrength"></span></div><p class="security-hint">Nên kết hợp chữ hoa, chữ thường, số và ký tự đặc biệt.</p></div>
          <div class="security-field"><label for="customerSecurityConfirmPassword">Xác nhận mật khẩu mới</label><div class="security-password-wrap"><input id="customerSecurityConfirmPassword" type="password" autocomplete="new-password" placeholder="Nhập lại mật khẩu mới"><button class="security-eye" type="button" data-target="customerSecurityConfirmPassword" aria-label="Hiện mật khẩu">◉</button></div></div>
        </div>
        <div id="passwordChangeStatus" class="security-status" role="status" aria-live="polite"></div>
        <div class="security-actions"><button id="customerChangePassword" class="btn" type="submit">Cập nhật mật khẩu</button></div>
        </form>
      </div>

      <div id="faceFlow" class="security-flow">
        <h2>Đăng ký khuôn mặt</h2>
        <p>Mẫu khuôn mặt được mã hóa trước khi lưu. Bạn có thể xóa đăng ký bất cứ lúc nào.</p>
        <div id="faceHistory" class="face-history" hidden>
          <div><p class="face-history-label">Lịch sử đăng ký gần nhất</p><p id="faceRegistrationStatus" class="face-history-value"></p></div>
          <div class="security-actions"><button id="customerFaceRemove" class="btn btn-secondary" type="button">Xóa đăng ký</button></div>
        </div>
        <div class="face-status-line"><span id="faceStatusDot" class="face-status-dot"></span><span id="faceStatusText">Chưa đăng ký khuôn mặt</span></div>
        <form id="customerFacePasswordForm">
          <div class="security-form-grid"><div class="security-field full"><label for="customerFaceSecurityCurrentPassword">Xác nhận bằng mật khẩu hiện tại</label><div class="security-password-wrap"><input id="customerFaceSecurityCurrentPassword" type="password" autocomplete="current-password" placeholder="Nhập mật khẩu hiện tại"><button class="security-eye" type="button" data-target="customerFaceSecurityCurrentPassword" aria-label="Hiện mật khẩu">◉</button></div></div></div>
          <div id="customerFacePasswordStatus" class="security-status" role="status" aria-live="polite"></div>
          <div class="security-actions"><button id="customerFaceStart" class="btn" type="submit">Xác nhận mật khẩu</button></div>
        </form>
        <form id="customerFaceScanForm" class="face-scan-form" hidden>
          <video id="customerFaceCamera" class="security-camera" autoplay muted playsinline></video>
          <div id="customerSecurityStatus" class="security-status" role="status" aria-live="polite"></div>
        </form>
      </div>
    </section>
  </main>
  <script>
    document.querySelectorAll('.security-option').forEach(function (option) {
      option.addEventListener('click', function () {
        document.querySelectorAll('.security-option').forEach(function (item) { item.classList.remove('active'); item.setAttribute('aria-selected', 'false'); });
        document.querySelectorAll('.security-flow').forEach(function (flow) { flow.classList.remove('active'); });
        option.classList.add('active');
        option.setAttribute('aria-selected', 'true');
        document.getElementById(option.dataset.flow).classList.add('active');
      });
    });
  </script>
  <script src="assets/js/i18n.js?v=20261223-2"></script>
  <script src="assets/js/security-settings.js"></script>
</body>
</html>
