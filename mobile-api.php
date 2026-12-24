<?php
session_start();
require_once 'config.php';
header('Content-Type: application/json; charset=utf-8');

function mobile_json($payload, $status = 200) {
    http_response_code($status);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    exit;
}

$action = $_GET['action'] ?? '';

if ($_SERVER['REQUEST_METHOD'] === 'POST' && $action === 'login') {
    $username = trim($_POST['username'] ?? '');
    $password = trim($_POST['password'] ?? '');
    if ($username === '' || $password === '') {
        mobile_json(['success' => false, 'error' => 'Vui lòng nhập mã khách hàng và mật khẩu.'], 422);
    }

    $stmt = $conn->prepare("SELECT maKH, hovaten, email, sodienthoai, quyen, matkhau FROM taikhoan WHERE maKH = ? AND trangthai = 'hoatdong' LIMIT 1");
    $stmt->bind_param('s', $username);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    $valid = $user && (password_verify($password, $user['matkhau']) || hash_equals((string) $user['matkhau'], $password));

    if (!$valid) {
        mobile_json(['success' => false, 'error' => 'Mã khách hàng hoặc mật khẩu không đúng.'], 401);
    }

    session_regenerate_id(true);
    $_SESSION['user'] = [
        'maKH' => $user['maKH'],
        'hovaten' => $user['hovaten'],
        'email' => $user['email'],
        'sodienthoai' => $user['sodienthoai'],
        'quyen' => $user['quyen']
    ];
    mobile_json(['success' => true, 'customer' => $_SESSION['user']]);
}

if ($action === 'session') {
    if (!isset($_SESSION['user'])) {
        mobile_json(['success' => false, 'error' => 'Phiên đăng nhập đã hết hạn.'], 401);
    }
    mobile_json(['success' => true, 'customer' => $_SESSION['user']]);
}

if ($_SERVER['REQUEST_METHOD'] === 'POST' && $action === 'logout') {
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $cookie = session_get_cookie_params();
        setcookie(
            session_name(),
            '',
            time() - 42000,
            $cookie['path'],
            $cookie['domain'],
            $cookie['secure'],
            $cookie['httponly']
        );
    }
    session_destroy();
    mobile_json(['success' => true]);
}

if ($action === 'invoice') {
    if (!isset($_SESSION['user'])) {
        mobile_json(['success' => false, 'error' => 'Phiên đăng nhập đã hết hạn.'], 401);
    }
    $maKH = $_SESSION['user']['maKH'];
    $thang = intval($_GET['thang'] ?? 0);
    $nam = intval($_GET['nam'] ?? 0);
    if ($thang < 1 || $thang > 12 || $nam < 2000 || $nam > 2100) {
        mobile_json(['success' => false, 'error' => 'Tháng hoặc năm không hợp lệ.'], 422);
    }

    $stmt = $conn->prepare(
        "SELECT c.chisocu, c.chisomoi, h.sodiendatieuthu, h.tongtien, h.trangthai " .
        "FROM chisodien c JOIN hoadon h ON c.maCSD = h.maCSD " .
        "WHERE c.maKH = ? AND c.thang = ? AND c.nam = ? LIMIT 1"
    );
    $stmt->bind_param('sii', $maKH, $thang, $nam);
    $stmt->execute();
    $invoice = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$invoice) {
        mobile_json(['success' => false, 'error' => 'Không tìm thấy hóa đơn cho kỳ đã chọn.'], 404);
    }

    mobile_json([
        'success' => true,
        'invoice' => [
            'period' => sprintf('%02d/%04d', $thang, $nam),
            'chisocu' => intval($invoice['chisocu']),
            'chisomoi' => intval($invoice['chisomoi']),
            'kwh' => intval($invoice['chisomoi']) - intval($invoice['chisocu']),
            'tongtien' => floatval($invoice['tongtien']),
            'trangthai' => $invoice['trangthai']
        ]
    ]);
}

mobile_json(['success' => false, 'error' => 'API action không hợp lệ.'], 404);
